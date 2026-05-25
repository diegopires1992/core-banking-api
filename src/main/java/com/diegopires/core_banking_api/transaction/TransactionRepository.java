package com.diegopires.core_banking_api.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromAccountOrToAccount(String fromAccount, String toAccount);

    Optional<Transaction> findByFromAccountAndToAccountAndAmountAndCreatedAtAfter(
            String fromAccount, String toAccount, BigDecimal amount, LocalDateTime after);
}
