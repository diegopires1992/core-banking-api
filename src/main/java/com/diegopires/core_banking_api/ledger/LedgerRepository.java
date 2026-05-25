package com.diegopires.core_banking_api.ledger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {

    // Busca todos os lançamentos de uma conta (extrato)
    List<LedgerEntry> findByAccountNumberOrderByCreatedAtDesc(String accountNumber);

    // Soma todos os CREDITs de uma conta
    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM LedgerEntry l WHERE l.accountNumber = :accountNumber AND l.entryType = 'CREDIT'")
    BigDecimal sumCredits(@Param("accountNumber") String accountNumber);

    // Soma todos os DEBITs de uma conta
    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM LedgerEntry l WHERE l.accountNumber = :accountNumber AND l.entryType = 'DEBIT'")
    BigDecimal sumDebits(@Param("accountNumber") String accountNumber);
}
