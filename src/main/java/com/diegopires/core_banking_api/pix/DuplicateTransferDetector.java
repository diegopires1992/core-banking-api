package com.diegopires.core_banking_api.pix;

import org.springframework.stereotype.Service;
import com.diegopires.core_banking_api.transaction.Transaction;
import com.diegopires.core_banking_api.transaction.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Regra anti-duplicidade: detecta PIX com mesmo valor + mesmo destino
 * dentro de 1 hora. O usuário pode forçar com forceTransfer = true.
 */
@Service
public class DuplicateTransferDetector {

    private static final int DUPLICATE_WINDOW_MINUTES = 60;

    private final TransactionRepository transactionRepository;

    public DuplicateTransferDetector(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Verifica se já existe uma transferência com mesmo origem + destino + valor
     * nos últimos 60 minutos.
     */
    public boolean isDuplicate(String fromAccount, String toAccount, BigDecimal amount) {
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(DUPLICATE_WINDOW_MINUTES);

        Optional<Transaction> existing = transactionRepository
                .findByFromAccountAndToAccountAndAmountAndCreatedAtAfter(
                        fromAccount, toAccount, amount, windowStart);

        return existing.isPresent();
    }
}
