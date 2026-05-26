package com.diegopires.core_banking_api.account;

import com.diegopires.core_banking_api.audit.AuditService;
import com.diegopires.core_banking_api.exception.BusinessException;
import com.diegopires.core_banking_api.exception.ResourceNotFoundException;
import com.diegopires.core_banking_api.ledger.LedgerService;
import com.diegopires.core_banking_api.outbox.OutboxService;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final LedgerService ledgerService;
    private final AuditService auditService;
    private final OutboxService outboxService;

    public AccountService(AccountRepository accountRepository, LedgerService ledgerService,
                          AuditService auditService, OutboxService outboxService) {
        this.accountRepository = accountRepository;
        this.ledgerService = ledgerService;
        this.auditService = auditService;
        this.outboxService = outboxService;
    }

    @Transactional
    public Account create(CreateAccountRequest request) {
        Account account = new Account();
        account.setAccountType(request.getAccountType());
        account.setHolderName(request.getHolderName());
        account.setDocument(request.getDocument());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());

        account.setAccountNumber(generateAccountNumber());

        if (!"PF".equals(account.getAccountType()) && !"PJ".equals(account.getAccountType())) {
            logger.warn("Invalid account type: {}", account.getAccountType());
            throw new BusinessException("accountType must be PF or PJ");
        }

        Account saved = accountRepository.save(account);
        logger.info("Account created: number={}, holder={}, type={}", saved.getAccountNumber(), saved.getHolderName(), saved.getAccountType());

        
        auditService.log("ACCOUNT_CREATED", "Account", saved.getId().toString(), "system",
                Map.of("accountNumber", saved.getAccountNumber(), "holderName", saved.getHolderName(),
                        "accountType", saved.getAccountType(), "document", saved.getDocument()));

        
        outboxService.saveEvent("account-events", "ACCOUNT_CREATED", saved.getAccountNumber(),
                Map.of("accountNumber", saved.getAccountNumber(), "holderName", saved.getHolderName(),
                        "accountType", saved.getAccountType()));

        return enrichWithBalance(saved);
    }

    public List<Account> findAll() {
        List<Account> accounts = accountRepository.findAll();
        accounts.forEach(this::enrichWithBalance);
        return accounts;
    }

    public Account findByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
        return enrichWithBalance(account);
    }

    public Account findByDocument(String document) {
        Account account = accountRepository.findByDocument(document)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for document: " + document));
        return enrichWithBalance(account);
    }

    
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("Deposit attempt with invalid amount: {}", amount);
            throw new BusinessException("Amount must be greater than zero");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        
        logger.info("Depositing amount={} to account={}", amount, accountNumber);
        ledgerService.deposit(accountNumber, amount, "Deposit");

        
        auditService.log("DEPOSIT", "Account", account.getId().toString(), "system",
                Map.of("accountNumber", accountNumber, "amount", amount));

        
        outboxService.saveEvent("account-events", "DEPOSIT", accountNumber,
                Map.of("accountNumber", accountNumber, "amount", amount));

        return enrichWithBalance(account);
    }

    
    private Account enrichWithBalance(Account account) {
        account.setBalance(ledgerService.getBalance(account.getAccountNumber()));
        return account;
    }

    private String generateAccountNumber() {
        return String.format("%08d", (int) (Math.random() * 100_000_000));
    }
}
