package com.diegopires.core_banking_api.pix;

import com.diegopires.core_banking_api.account.Account;
import com.diegopires.core_banking_api.account.AccountRepository;
import com.diegopires.core_banking_api.transaction.Transaction;
import com.diegopires.core_banking_api.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PixTransferService {

    private static final int MAX_PIX_KEYS = 5;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PixKeyRepository pixKeyRepository;

    public PixTransferService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              PixKeyRepository pixKeyRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.pixKeyRepository = pixKeyRepository;
    }

    /**
     * Registra uma chave PIX para a conta.
     * Limite: 5 chaves por conta.
     */
    @Transactional
    public PixKey registerKey(Long accountId, String keyType, String keyValue) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        long currentKeys = pixKeyRepository.countByAccountId(accountId);
        if (currentKeys >= MAX_PIX_KEYS) {
            throw new RuntimeException("Maximum of " + MAX_PIX_KEYS + " PIX keys per account reached");
        }

        // Para chave aleatória, gera UUID automaticamente
        if ("RANDOM".equals(keyType)) {
            keyValue = UUID.randomUUID().toString();
        }

        PixKey pixKey = new PixKey(keyType, keyValue, account);
        return pixKeyRepository.save(pixKey);
    }

    /**
     * Lista chaves PIX de uma conta.
     */
    public List<PixKey> getKeysByAccount(Long accountId) {
        return pixKeyRepository.findByAccountId(accountId);
    }

    /**
     * Transferência PIX: busca conta destino pela chave PIX.
     */
    @Transactional
    public Transaction transfer(PixTransferRequest request) {
        // 1. Busca a conta ORIGEM pelo número da conta
        Account from = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new RuntimeException("Source account not found"));

        // 2. Busca a conta DESTINO pela chave PIX
        PixKey destinationKey = pixKeyRepository.findByKeyValue(request.getToPixKey())
                .orElseThrow(() -> new RuntimeException("PIX key not found"));
        Account to = destinationKey.getAccount();

        // 3. Valida saldo suficiente
        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // 4. Debita origem e credita destino
        from.setBalance(from.getBalance().subtract(request.getAmount()));
        to.setBalance(to.getBalance().add(request.getAmount()));

        accountRepository.save(from);
        accountRepository.save(to);

        // 5. Registra a transação
        Transaction transaction = new Transaction();
        transaction.setFromAccount(from.getAccountNumber());
        transaction.setToAccount(to.getAccountNumber());
        transaction.setAmount(request.getAmount());
        transaction.setType("PIX");

        return transactionRepository.save(transaction);
    }
}
