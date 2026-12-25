package com.bank.whitebox;

import org.junit.jupiter.api.Test;

import static com.bank.TransactionProcessor.validateTransactionMetrics;
import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessorTest {

    // Branch: status == "Closed" -> true
    @Test
    void testClosedAccount() {
        assertFalse(validateTransactionMetrics(50, 1000, "Closed", 750));
    }

    // Branch: amount <= 0 -> true (negative)
    @Test
    void testNegativeAmount() {
        assertFalse(validateTransactionMetrics(-50, 1000, "Verified", 750));
    }

    // Branch: amount <= 0 -> true (zero)
    @Test
    void testZeroAmount() {
        assertFalse(validateTransactionMetrics(0, 1000, "Verified", 750));
    }

    // Branch: Suspended && amount > 100 -> true
    @Test
    void testSuspendedOver100() {
        assertFalse(validateTransactionMetrics(150, 1000, "Suspended", 750));
    }

    // Branch: Suspended && amount > 100 -> false (boundary 100)
    @Test
    void testSuspendedAt100Boundary() {
        assertTrue(validateTransactionMetrics(100, 1000, "Suspended", 700));
    }

    // Branch: Suspended (amount <= 100) & creditScore < 600 (amount <= 500) -> false
    @Test
    void testSuspendedLowCreditUnder100() {
        assertTrue(validateTransactionMetrics(50, 1000, "Suspended", 500));
    }

    // Branch: creditScore < 600 && amount > 500 -> true
    @Test
    void testLowCreditOver500() {
        assertFalse(validateTransactionMetrics(600, 1000, "Verified", 550));
    }

    // Branch: creditScore < 600 && amount > 500 -> false (boundary 500)
    @Test
    void testLowCreditAt500Boundary() {
        assertTrue(validateTransactionMetrics(500, 1000, "Verified", 599));
    }

    // Branch: creditScore < 600 -> false (boundary 600)
    @Test
    void testCreditScoreAt600Boundary() {
        assertTrue(validateTransactionMetrics(1000, 2000, "Verified", 600));
    }

    // Branch: all checks false -> valid transaction
    @Test
    void testValidTransaction() {
        assertTrue(validateTransactionMetrics(250, 1000, "Verified", 750));
    }

    // State-diagram assumption: Unverified accounts cannot transact
    @Test
    void testUnverifiedAccount() {
        assertFalse(validateTransactionMetrics(50, 1000, "Unverified", 750));
    }
}
