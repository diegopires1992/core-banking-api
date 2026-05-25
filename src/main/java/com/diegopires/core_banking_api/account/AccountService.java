package com.diegopires.core_banking_api.account;

import com.diegopires.core_banking_api.ledger.LedgerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final LedgerService ledgerService;

    public AccountService(AccountRepository accountRepository, LedgerService ledgerService) {
        this.accountRepository = accountRepository;
        this.ledgerService = ledgerService;
    }

    public Account create(CreateAccountRequest request) {
        Account account = new Account();
        account.setAccountType(request.getAccountType());
        account.setHolderName(request.getHolderName());
        account.setDocument(request.getDocument());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());

        account.setAccountNumber(generateAccountNumber());

        if (!"PF".equals(account.getAccountType()) && !"PJ".equals(account.getAccountType())) {
            throw new RuntimeException("accountType must be PF or PJ");
        }

        return accountRepository.save(account);
    }

    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    public Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
    }

    public Account findByDocument(String document) {
        return accountRepository.findByDocument(document)
                .orElseThrow(() -> new RuntimeException("Account not found for document: " + document));
    }

    /**
     * Depósito agora registra no Ledger E atualiza o balance (cache).
     * O Ledger é a fonte de verdade; o balance na Account é só para consulta rápida.
     */
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        Account account = findByAccountNumber(accountNumber);

        // Registra no Ledger (fonte de verdade)
        ledgerService.deposit(accountNumber, amount, "Deposit");

        // Atualiza cache do balance na Account (para consulta rápida)
        account.setBalance(ledgerService.getBalance(accountNumber));
        return accountRepository.save(account);
    }

    private String generateAccountNumber() {
        return String.format("%08d", (int) (Math.random() * 100_000_000));
    }
}
