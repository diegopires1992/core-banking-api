package com.diegopires.core_banking_api.ledger;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cada movimentação financeira vira um LedgerEntry.
 * Funciona como um extrato contábil — nunca é editado ou deletado.
 * O saldo é calculado pela soma: CREDIT - DEBIT.
 */
@Entity
@Table(name = "ledger_entries")
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Número da conta que esse lançamento pertence
    @Column(nullable = false)
    private String accountNumber;

    // CREDIT (dinheiro entrando) ou DEBIT (dinheiro saindo)
    @Column(nullable = false)
    private String entryType;

    // Valor do lançamento (sempre positivo)
    @Column(nullable = false)
    private BigDecimal amount;

    // Descrição legível: "PIX sent", "PIX received", "Deposit"
    @Column(nullable = false)
    private String description;

    // Agrupa os lançamentos de uma mesma operação (ex: os 2 lados de um PIX)
    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public LedgerEntry() {}

    public LedgerEntry(String accountNumber, String entryType, BigDecimal amount,
                       String description, String transactionId) {
        this.accountNumber = accountNumber;
        this.entryType = entryType;
        this.amount = amount;
        this.description = description;
        this.transactionId = transactionId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getEntryType() { return entryType; }
    public void setEntryType(String entryType) { this.entryType = entryType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
