package com.diegopires.core_banking_api.account;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account create(CreateAccountRequest request) {
        Account account = new Account();
        account.setAccountType(request.getAccountType());
        account.setHolderName(request.getHolderName());
        account.setDocument(request.getDocument());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());

        // Gera número da conta automaticamente (o cliente não precisa enviar)
        account.setAccountNumber(generateAccountNumber());

        // Valida tipo de conta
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

    public Account deposit(String accountNumber, java.math.BigDecimal amount) {
        if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        Account account = findByAccountNumber(accountNumber);
        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }

    private String generateAccountNumber() {
        // Gera um número de conta com 8 dígitos
        return String.format("%08d", (int) (Math.random() * 100_000_000));
    }
}
