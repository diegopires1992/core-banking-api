package com.diegopires.core_banking_api.transaction;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<Transaction> findAll() {
        return transactionService.findAll();
    }

    @GetMapping("/account/{accountNumber}")
    public List<Transaction> findByAccount(@PathVariable String accountNumber) {
        return transactionService.findByAccount(accountNumber);
    }
}
