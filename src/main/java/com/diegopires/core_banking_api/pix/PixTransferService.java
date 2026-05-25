package com.diegopires.core_banking_api.pix;

import com.diegopires.core_banking_api.account.Account;
import com.diegopires.core_banking_api.account.AccountRepository;
import com.diegopires.core_banking_api.ledger.LedgerService;
import com.diegopires.core_banking_api.transaction.Transaction;
import com.diegopires.core_banking_api.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PixTransferService {

    private static final int MAX_PIX_KEYS = 5;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PixKeyRepository pixKeyRepository;
    private final LedgerService ledgerService;

    public PixTransferService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              PixKeyRepository pixKeyRepository,
                              LedgerService ledgerService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.pixKeyRepository = pixKeyRepository;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public PixKey registerKey(Long accountId, String keyType, String keyValue) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        long currentKeys = pixKeyRepository.countByAccountId(accountId);
        if (currentKeys >= MAX_PIX_KEYS) {
            throw new RuntimeException("Maximum of " + MAX_PIX_KEYS + " PIX keys per account reached");
        }

        if ("RANDOM".equals(keyType)) {
            keyValue = UUID.randomUUID().toString();
        }

        PixKey pixKey = new PixKey(keyType, keyValue, account);
        return pixKeyRepository.save(pixKey);
    }

    public List<PixKey> getKeysByAccount(Long accountId) {
        return pixKeyRepository.findByAccountId(accountId);
    }

    /**
     * Resolve o número da conta a partir de uma chave PIX.
     */
    public String resolveAccountByPixKey(String pixKeyValue) {
        PixKey key = pixKeyRepository.findByKeyValue(pixKeyValue)
                .orElseThrow(() -> new RuntimeException("PIX key not found"));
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
                    return new RuntimeException("Source account not found");
                });

        // 3. Busca conta destino pela chave PIX
        PixKey destinationKey = pixKeyRepository.findByKeyValue(request.getToPixKey())
                .orElseThrow(() -> {
                    transaction.setStatus("FAILED");
                    transactionRepository.save(transaction);
                    return new RuntimeException("PIX key not found");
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
            throw new RuntimeException("Insufficient balance");
        }

        // 6. Registra no Ledger (DEBIT na origem + CREDIT no destino)
        ledgerService.transfer(from.getAccountNumber(), to.getAccountNumber(),
                request.getAmount(), "PIX");

        // 7. Sucesso → COMPLETED
        transaction.setStatus("COMPLETED");
        return transactionRepository.save(transaction);
    }
}
