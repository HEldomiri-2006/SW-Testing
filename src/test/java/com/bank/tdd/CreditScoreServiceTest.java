package com.bank.tdd;

import com.bank.CreditScoreService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreditScoreServiceTest {
    private final String INVALID_SCORE_MSG = "Invalid credit score. Score must be between 300 and 850.";
    private final String DENIED_MSG = "Transaction denied: Credit score below 600 threshold for high-value requests.";
    // Test-Driven Development (TDD) tests for CreditScoreService
    final CreditScoreService creditScoreService = new CreditScoreService();
    //step 1: test closed and suspended
    //use any amount and credit score
    @Test
    void testClosed() {
        assertEquals(false, creditScoreService.checkCreditScore(1  , 30 , "Closed"));
    }
    @Test
    void testSuspended() {
        assertEquals(false, creditScoreService.checkCreditScore(1  , 30 , "Suspended"));
    }
    //conclusion: add conditions to return false if account closed or suspended

    //step 2: test equivalence partitions for creditScore
    @Test
    void testLessThan300() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> creditScoreService.checkCreditScore(250, 50, "Verified")
        );
        assertEquals(INVALID_SCORE_MSG, ex.getMessage());
    }
    @Test
    void testMoreThan850() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> creditScoreService.checkCreditScore(900, 50, "Verified")
        );
        assertEquals(INVALID_SCORE_MSG, ex.getMessage());
    }
    @Test
    void testWithin300And850() {
        assertEquals(true, creditScoreService.checkCreditScore(575  , 50 , "Verified"));
    }
    //conclusion: add conditions to throw exceptions if credit score > 850 or less than 300

    //step 3: test business logic
    @Test
    void testAmountLessThan500AndStatusVerified() {
        assertEquals(true, creditScoreService.checkCreditScore(350  , 300.00 , "Verified"));
        assertEquals("", creditScoreService.getFailureMsg());
    }
    @Test
    void testAmountGreaterThan500AndScoreGE600() {
        assertEquals(true, creditScoreService.checkCreditScore(600  , 700.00 , "Verified"));
        assertEquals("", creditScoreService.getFailureMsg());
    }
    @Test
    void testAmountGreaterThan500AndScoreLT600() {
        assertEquals(false, creditScoreService.checkCreditScore(400  , 70000.00 , "Verified"));
        assertEquals(DENIED_MSG, creditScoreService.getFailureMsg());
    }
    //conclusion: add if condition to check amount threshold and creditScore Threshold

    //the main test cases are now all done, more extra tests can be done (ie. BVA) to test the class more in depth
}
