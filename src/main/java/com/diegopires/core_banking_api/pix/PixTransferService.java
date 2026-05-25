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
     * Transferência PIX usando Ledger.
     * 1. Valida saldo pelo Ledger (fonte de verdade)
     * 2. Registra os lançamentos no Ledger (DEBIT + CREDIT)
     * 3. Atualiza o cache de balance nas contas
     * 4. Registra a transação para histórico
     */
    @Transactional
    public Transaction transfer(PixTransferRequest request) {
        // 1. Busca conta origem
        Account from = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new RuntimeException("Source account not found"));

        // 2. Busca conta destino pela chave PIX
        PixKey destinationKey = pixKeyRepository.findByKeyValue(request.getToPixKey())
                .orElseThrow(() -> new RuntimeException("PIX key not found"));
        Account to = destinationKey.getAccount();

        // 3. Valida saldo pelo LEDGER (fonte de verdade, não pelo balance da Account)
        BigDecimal currentBalance = ledgerService.getBalance(from.getAccountNumber());
        if (currentBalance.compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // 4. Registra no Ledger (DEBIT na origem + CREDIT no destino)
        ledgerService.transfer(from.getAccountNumber(), to.getAccountNumber(),
                request.getAmount(), "PIX");

        // 5. Atualiza cache do balance nas contas
        from.setBalance(ledgerService.getBalance(from.getAccountNumber()));
        to.setBalance(ledgerService.getBalance(to.getAccountNumber()));
        accountRepository.save(from);
        accountRepository.save(to);

        // 6. Registra transação para histórico
        Transaction transaction = new Transaction();
        transaction.setFromAccount(from.getAccountNumber());
        transaction.setToAccount(to.getAccountNumber());
        transaction.setAmount(request.getAmount());
        transaction.setType("PIX");

        return transactionRepository.save(transaction);
    }
}
