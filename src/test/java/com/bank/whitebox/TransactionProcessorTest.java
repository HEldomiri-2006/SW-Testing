package com.bank.whitebox;

import com.bank.TransactionProcessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessorTest {

    // Covers Branch [line 7]: status.equals("Closed") == true -> Path P1: N1->N2(T)->N8->N10
    @Test
    @DisplayName("validateTransactionMetrics: Closed account returns false")
    void testValidate_ClosedAccount_ReturnsFalse() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(50.0, 1000.0, "Closed", 750));
    }

    // Covers Branch [line 10]: Closed == false, amount <= 0 == true (negative) -> Path P2: N1->N2(F)->N3(T)->N8->N10
    @Test
    @DisplayName("validateTransactionMetrics: Negative amount returns false")
    void testValidate_NegativeAmount_ReturnsFalse() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(-50.0, 1000.0, "Verified", 750));
    }

    // Covers Branch [line 10]: Closed == false, amount <= 0 == true (zero boundary) -> Path P2: N1->N2(F)->N3(T)->N8->N10
    @Test
    @DisplayName("validateTransactionMetrics: Zero amount boundary returns false")
    void testValidate_ZeroAmount_ReturnsFalse() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(0.0, 1000.0, "Verified", 750));
    }

    // Covers Branch [line 13]: status.equals("Suspended") == true, amount > 100.0 == true -> Path P3: N1->N2(F)->N3(F)->N4(T)->N5(T)->N8->N10
    @Test
    @DisplayName("validateTransactionMetrics: Suspended account with amount > 100 returns false")
    void testValidate_SuspendedAndAmountOver100_ReturnsFalse() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(150.0, 1000.0, "Suspended", 750));
    }

    // Covers Branch [line 13, 16]: Suspended == true, amount > 100.0 == false (boundary 100.0), creditScore < 600 == false -> Path P7: N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(F)->N9->N10
    @Test
    @DisplayName("validateTransactionMetrics: Suspended account at 100.0 boundary with high credit returns true")
    void testValidate_SuspendedAndAmountAt100Boundary_HighCredit_ReturnsTrue() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(100.0, 1000.0, "Suspended", 700));
    }

    // Covers Branch [line 13, 16]: Suspended == true, amount > 100.0 == false, creditScore < 600 == true, amount > 500.0 == false -> Path N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(T)->N7(F)->N9->N10
    @Test
    @DisplayName("validateTransactionMetrics: Suspended account with amount <= 100 and low credit returns true")
    void testValidate_SuspendedAndAmountUnder100_LowCredit_ReturnsTrue() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(50.0, 1000.0, "Suspended", 500));
    }

    // Covers Branch [line 16]: Suspended == false, creditScore < 600 == true, amount > 500.0 == true -> Path P4: N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(T)->N8->N10
    @Test
    @DisplayName("validateTransactionMetrics: Low credit score (< 600) with amount > 500 returns false")
    void testValidate_LowCreditAndAmountOver500_ReturnsFalse() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(600.0, 1000.0, "Verified", 550));
    }

    // Covers Branch [line 16]: Suspended == false, creditScore < 600 == true, amount > 500.0 == false (boundary 500.0) -> Path P6: N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(F)->N9->N10
    @Test
    @DisplayName("validateTransactionMetrics: Low credit score (< 600) at 500.0 boundary returns true")
    void testValidate_LowCreditAndAmountAt500Boundary_ReturnsTrue() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(500.0, 1000.0, "Verified", 599));
    }

    // Covers Branch [line 16]: Suspended == false, creditScore < 600 == false (boundary 600) -> Path P5: N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10
    @Test
    @DisplayName("validateTransactionMetrics: Verified account at creditScore 600 boundary with high amount returns true")
    void testValidate_VerifiedAndCreditScoreAt600BoundaryHighAmount_ReturnsTrue() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(1000.0, 2000.0, "Verified", 600));
    }

    // Covers Branch [line 13, 16]: Suspended == false, creditScore < 600 == false -> Path P5: N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10
    @Test
    @DisplayName("validateTransactionMetrics: Verified account with high credit and standard amount returns true")
    void testValidate_VerifiedHighCreditStandardAmount_ReturnsTrue() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(250.0, 1000.0, "Verified", 750));
    }
}
