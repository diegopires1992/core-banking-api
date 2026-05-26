package com.diegopires.core_banking_api.unit;

import com.diegopires.core_banking_api.ledger.LedgerEntry;
import com.diegopires.core_banking_api.ledger.LedgerRepository;
import com.diegopires.core_banking_api.ledger.LedgerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LedgerServiceTest {

    @Mock
    private LedgerRepository ledgerRepository;

    @InjectMocks
    private LedgerService ledgerService;

    private static final String ACCOUNT_NUMBER = "ACC-001";

    // ==========================================
    // getBalance() tests
    // ==========================================

    @Test
    @DisplayName("Should return zero balance when account has no entries")
    void getBalance_shouldReturnZero_whenNoEntries() {
        // Arrange
        when(ledgerRepository.sumCredits(ACCOUNT_NUMBER)).thenReturn(BigDecimal.ZERO);
        when(ledgerRepository.sumDebits(ACCOUNT_NUMBER)).thenReturn(BigDecimal.ZERO);

        // Act
        BigDecimal balance = ledgerService.getBalance(ACCOUNT_NUMBER);

        // Assert
        assertEquals(BigDecimal.ZERO, balance);
    }

    @Test
    @DisplayName("Should calculate balance correctly: CREDITS - DEBITS")
    void getBalance_shouldCalculateCorrectly() {
        // Arrange: 1000 credits, 300 debits → balance = 700
        when(ledgerRepository.sumCredits(ACCOUNT_NUMBER)).thenReturn(new BigDecimal("1000"));
        when(ledgerRepository.sumDebits(ACCOUNT_NUMBER)).thenReturn(new BigDecimal("300"));

        // Act
        BigDecimal balance = ledgerService.getBalance(ACCOUNT_NUMBER);

        // Assert
        assertEquals(new BigDecimal("700"), balance);
    }

    @Test
    @DisplayName("Should return negative balance when debits exceed credits")
    void getBalance_shouldReturnNegative_whenDebitsExceedCredits() {
        // Arrange
        when(ledgerRepository.sumCredits(ACCOUNT_NUMBER)).thenReturn(new BigDecimal("100"));
        when(ledgerRepository.sumDebits(ACCOUNT_NUMBER)).thenReturn(new BigDecimal("500"));

        // Act
        BigDecimal balance = ledgerService.getBalance(ACCOUNT_NUMBER);

        // Assert
        assertEquals(new BigDecimal("-400"), balance);
    }

    // ==========================================
    // deposit() tests
    // ==========================================

    @Test
    @DisplayName("Should create a CREDIT entry when depositing")
    void deposit_shouldCreateCreditEntry() {
        // Arrange
        when(ledgerRepository.save(any(LedgerEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        LedgerEntry entry = ledgerService.deposit(ACCOUNT_NUMBER, new BigDecimal("500"), "Deposit");

        // Assert
        assertEquals("CREDIT", entry.getEntryType());
        assertEquals(new BigDecimal("500"), entry.getAmount());
        assertEquals(ACCOUNT_NUMBER, entry.getAccountNumber());
        assertEquals("Deposit", entry.getDescription());
        verify(ledgerRepository, times(1)).save(any(LedgerEntry.class));
    }

    @Test
    @DisplayName("Should generate unique transactionId per deposit")
    void deposit_shouldGenerateUniqueTransactionId() {
        when(ledgerRepository.save(any(LedgerEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        LedgerEntry entry1 = ledgerService.deposit(ACCOUNT_NUMBER, new BigDecimal("100"), "Dep 1");
        LedgerEntry entry2 = ledgerService.deposit(ACCOUNT_NUMBER, new BigDecimal("200"), "Dep 2");

        // Assert
        assertNotNull(entry1.getTransactionId());
        assertNotNull(entry2.getTransactionId());
        assertNotEquals(entry1.getTransactionId(), entry2.getTransactionId());
    }

    // ==========================================
    // transfer() tests
    // ==========================================

    @Test
    @DisplayName("Should create DEBIT on source and CREDIT on destination")
    void transfer_shouldCreateDebitAndCredit() {
        // Arrange
        when(ledgerRepository.save(any(LedgerEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        String transactionId = ledgerService.transfer(
                "ACC-001", "ACC-002", new BigDecimal("250"), "PIX"
        );

        // Assert
        verify(ledgerRepository, times(2)).save(any(LedgerEntry.class));
        assertNotNull(transactionId);
    }

    @Test
    @DisplayName("Should append ' sent' and ' received' to transfer descriptions")
    void transfer_shouldAppendSuffixesToDescription() {
        // Arrange
        when(ledgerRepository.save(any(LedgerEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ledgerService.transfer("ACC-001", "ACC-002", new BigDecimal("100"), "PIX");

        // Assert
        verify(ledgerRepository).save(argThat(entry ->
                entry.getEntryType().equals("DEBIT") &&
                entry.getDescription().equals("PIX sent") &&
                entry.getAccountNumber().equals("ACC-001")
        ));

        verify(ledgerRepository).save(argThat(entry ->
                entry.getEntryType().equals("CREDIT") &&
                entry.getDescription().equals("PIX received") &&
                entry.getAccountNumber().equals("ACC-002")
        ));
    }

    @Test
    @DisplayName("Should return a valid non-empty transactionId")
    void transfer_shouldReturnValidTransactionId() {
        when(ledgerRepository.save(any(LedgerEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        String transactionId = ledgerService.transfer(
                "ACC-001", "ACC-002", new BigDecimal("100"), "PIX"
        );

        // Assert
        assertNotNull(transactionId);
        assertFalse(transactionId.isEmpty());
    }
}
