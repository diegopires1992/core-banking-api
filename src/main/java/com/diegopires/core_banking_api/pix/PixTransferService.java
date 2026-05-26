package com.diegopires.core_banking_api.pix;

import com.diegopires.core_banking_api.account.Account;
import com.diegopires.core_banking_api.account.AccountRepository;
import com.diegopires.core_banking_api.audit.AuditService;
import com.diegopires.core_banking_api.exception.BusinessException;
import com.diegopires.core_banking_api.exception.ResourceNotFoundException;
import com.diegopires.core_banking_api.ledger.LedgerService;
import com.diegopires.core_banking_api.outbox.OutboxService;
import com.diegopires.core_banking_api.transaction.Transaction;
import com.diegopires.core_banking_api.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PixTransferService {

    private static final int MAX_PIX_KEYS = 5;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PixKeyRepository pixKeyRepository;
    private final LedgerService ledgerService;
    private final AuditService auditService;
    private final OutboxService outboxService;

    public PixTransferService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              PixKeyRepository pixKeyRepository,
                              LedgerService ledgerService,
                              AuditService auditService,
                              OutboxService outboxService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.pixKeyRepository = pixKeyRepository;
        this.ledgerService = ledgerService;
        this.auditService = auditService;
        this.outboxService = outboxService;
    }

    @Transactional
    public PixKey registerKey(Long accountId, String keyType, String keyValue) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        long currentKeys = pixKeyRepository.countByAccountId(accountId);
        if (currentKeys >= MAX_PIX_KEYS) {
            throw new BusinessException("Maximum of " + MAX_PIX_KEYS + " PIX keys per account reached");
        }

        if ("RANDOM".equals(keyType)) {
            keyValue = UUID.randomUUID().toString();
        }

        PixKey pixKey = new PixKey(keyType, keyValue, account);
        PixKey saved = pixKeyRepository.save(pixKey);

        // Audit: registra criação de chave PIX
        auditService.log("PIX_KEY_CREATED", "PixKey", saved.getId().toString(), "system",
                Map.of("accountId", accountId, "keyType", keyType, "keyValue", saved.getKeyValue()));

        return saved;
    }

    public List<PixKey> getKeysByAccount(Long accountId) {
        return pixKeyRepository.findByAccountId(accountId);
    }

    /**
     * Resolve o número da conta a partir de uma chave PIX.
     */
    public String resolveAccountByPixKey(String pixKeyValue) {
        PixKey key = pixKeyRepository.findByKeyValue(pixKeyValue)
                .orElseThrow(() -> new ResourceNotFoundException("PIX key not found"));
        return key.getAccount().getAccountNumber();
    }

    /**
     * Transferência PIX usando Ledger com ciclo de status.
     * PENDING → PROCESSING → COMPLETED (ou FAILED)
     */
    @Transactional
    public Transaction transfer(PixTransferRequest request) {
        // 1. Cria transação com status PENDING
        Transaction transaction = new Transaction();
        transaction.setFromAccount(request.getFromAccountNumber());
        transaction.setAmount(request.getAmount());
        transaction.setType("PIX");
        transaction.setStatus("PENDING");

        // 2. Busca conta origem
        Account from = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> {
                    transaction.setStatus("FAILED");
                    transactionRepository.save(transaction);
                    return new ResourceNotFoundException("Source account not found");
                });

        // 3. Busca conta destino pela chave PIX
        PixKey destinationKey = pixKeyRepository.findByKeyValue(request.getToPixKey())
                .orElseThrow(() -> {
                    transaction.setStatus("FAILED");
                    transactionRepository.save(transaction);
                    return new ResourceNotFoundException("PIX key not found");
                });
        Account to = destinationKey.getAccount();
        transaction.setToAccount(to.getAccountNumber());

        // 4. Muda para PROCESSING (validações em andamento)
        transaction.setStatus("PROCESSING");
        transactionRepository.save(transaction);

        // 5. Valida saldo pelo LEDGER
        BigDecimal currentBalance = ledgerService.getBalance(from.getAccountNumber());
        if (currentBalance.compareTo(request.getAmount()) < 0) {
            transaction.setStatus("FAILED");
            transactionRepository.save(transaction);

            // Audit: registra falha
            auditService.log("PIX_TRANSFER_FAILED", "Transaction", transaction.getId().toString(), "system",
                    Map.of("reason", "Insufficient balance", "fromAccount", from.getAccountNumber(),
                            "amount", request.getAmount(), "balance", currentBalance));

            throw new BusinessException("Insufficient balance");
        }

        // 6. Registra no Ledger (DEBIT na origem + CREDIT no destino)
        ledgerService.transfer(from.getAccountNumber(), to.getAccountNumber(),
                request.getAmount(), "PIX");

        // 7. Sucesso → COMPLETED
        transaction.setStatus("COMPLETED");
        Transaction saved = transactionRepository.save(transaction);

        // Audit: registra transferência PIX com sucesso
        auditService.log("PIX_TRANSFER_COMPLETED", "Transaction", saved.getId().toString(), "system",
                Map.of("fromAccount", from.getAccountNumber(), "toAccount", to.getAccountNumber(),
                        "amount", request.getAmount(), "toPixKey", request.getToPixKey()));

        // Outbox: publica evento para Kafka (notificações, anti-fraude, etc.)
        outboxService.saveEvent("pix-transfer", "PIX_COMPLETED", from.getAccountNumber(),
                Map.of("transactionId", saved.getId(), "fromAccount", from.getAccountNumber(),
                        "toAccount", to.getAccountNumber(), "amount", request.getAmount()));

        return saved;
    }
}
