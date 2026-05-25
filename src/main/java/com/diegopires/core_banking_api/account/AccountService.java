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

        Account saved = accountRepository.save(account);
        return enrichWithBalance(saved);
    }

    public List<Account> findAll() {
        List<Account> accounts = accountRepository.findAll();
        accounts.forEach(this::enrichWithBalance);
        return accounts;
    }

    public Account findByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
        return enrichWithBalance(account);
    }

    public Account findByDocument(String document) {
        Account account = accountRepository.findByDocument(document)
                .orElseThrow(() -> new RuntimeException("Account not found for document: " + document));
        return enrichWithBalance(account);
    }

    /**
     * Depósito registra no Ledger e retorna a conta com saldo atualizado.
     */
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        // Registra no Ledger (fonte de verdade)
        ledgerService.deposit(accountNumber, amount, "Deposit");

        return enrichWithBalance(account);
    }

    /**
     * Preenche o campo balance com o saldo calculado pelo Ledger.
     * Como balance é @Transient, não existe no banco — é calculado toda vez.
     */
    private Account enrichWithBalance(Account account) {
        account.setBalance(ledgerService.getBalance(account.getAccountNumber()));
        return account;
    }

    private String generateAccountNumber() {
        return String.format("%08d", (int) (Math.random() * 100_000_000));
    }
}
