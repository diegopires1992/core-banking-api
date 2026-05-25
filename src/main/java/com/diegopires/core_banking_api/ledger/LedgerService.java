package com.diegopires.core_banking_api.ledger;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Responsável por registrar lançamentos e calcular saldo.
 * Toda movimentação financeira DEVE passar por aqui.
 */
@Service
public class LedgerService {

    private final LedgerRepository ledgerRepository;

    public LedgerService(LedgerRepository ledgerRepository) {
        this.ledgerRepository = ledgerRepository;
    }

    /**
     * Calcula o saldo atual: soma dos CREDITs - soma dos DEBITs.
     * Essa é a fonte de verdade do saldo da conta.
     */
    public BigDecimal getBalance(String accountNumber) {
        BigDecimal credits = ledgerRepository.sumCredits(accountNumber);
        BigDecimal debits = ledgerRepository.sumDebits(accountNumber);
        return credits.subtract(debits);
    }

    /**
     * Registra um depósito (apenas CREDIT, pois o dinheiro "aparece" na conta).
     */
    public LedgerEntry deposit(String accountNumber, BigDecimal amount, String description) {
        String transactionId = UUID.randomUUID().toString();

        LedgerEntry entry = new LedgerEntry(
                accountNumber,
                "CREDIT",
                amount,
                description,
                transactionId
        );

        return ledgerRepository.save(entry);
    }

    /**
     * Registra uma transferência (DEBIT na origem + CREDIT no destino).
     * Os dois lançamentos compartilham o mesmo transactionId.
     */
    public String transfer(String fromAccountNumber, String toAccountNumber,
                           BigDecimal amount, String description) {
        String transactionId = UUID.randomUUID().toString();

        // Lançamento de SAÍDA na conta origem
        LedgerEntry debit = new LedgerEntry(
                fromAccountNumber,
                "DEBIT",
                amount,
                description + " sent",
                transactionId
        );

        // Lançamento de ENTRADA na conta destino
        LedgerEntry credit = new LedgerEntry(
                toAccountNumber,
                "CREDIT",
                amount,
                description + " received",
                transactionId
        );

        ledgerRepository.save(debit);
        ledgerRepository.save(credit);

        return transactionId;
    }

    /**
     * Extrato da conta — todos os lançamentos ordenados por data.
     */
    public List<LedgerEntry> getStatement(String accountNumber) {
        return ledgerRepository.findByAccountNumberOrderByCreatedAtDesc(accountNumber);
    }
}
