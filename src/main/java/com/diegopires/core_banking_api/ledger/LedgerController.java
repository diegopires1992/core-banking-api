package com.diegopires.core_banking_api.ledger;

import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    // Extrato completo da conta (todos os lançamentos)
    @GetMapping("/{accountNumber}")
    public List<LedgerEntry> getStatement(@PathVariable String accountNumber) {
        return ledgerService.getStatement(accountNumber);
    }

    // Saldo atual calculado pelo Ledger (fonte de verdade)
    @GetMapping("/{accountNumber}/balance")
    public BigDecimal getBalance(@PathVariable String accountNumber) {
        return ledgerService.getBalance(accountNumber);
    }
}
