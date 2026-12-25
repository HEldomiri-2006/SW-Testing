package com.bank.tdd;

import com.bank.CreditScoreService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CreditScoreServiceTest {
    private final CreditScoreService service = new CreditScoreService();

    @ParameterizedTest
    @CsvSource({
            "Closed,     299,  50.00",
            "Suspended,  851,  50.00",
            "Closed,     850, 700.00",
            "Suspended,  850, 700.00"
    })
    void rejectsClosedOrSuspendedAccountsBeforeCheckingScore(String status, int score, double amount) {
        assertFalse(service.checkCreditScore(score, amount, status));
        assertEquals("", service.getFailureMsg());
    }

    @ParameterizedTest
    @CsvSource({"299, 500.00", "851, 500.01"})
    void rejectsScoresOutsideInclusiveRange(int score, double amount) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.checkCreditScore(score, amount, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", error.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "300, 499.99",
            "599, 500.00",
            "600, 500.01",
            "850, 1000.00"
    })
    void approvesEligibleVerifiedRequests(int score, double amount) {
        assertTrue(service.checkCreditScore(score, amount, "Verified"));
        assertEquals("", service.getFailureMsg());
    }

    @ParameterizedTest
    @CsvSource({"300, 700.00", "599, 500.01"})
    void deniesHighValueRequestsBelow600(int score, double amount) {
        assertFalse(service.checkCreditScore(score, amount, "Verified"));
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                service.getFailureMsg());
    }

    @Test
    void approvalClearsPreviousDenial() {
        assertFalse(service.checkCreditScore(599, 500.01, "Verified"));
        assertTrue(service.checkCreditScore(600, 500.01, "Verified"));
        assertEquals("", service.getFailureMsg());
    }
}
