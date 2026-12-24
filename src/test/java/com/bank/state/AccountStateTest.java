package com.bank.state;

import com.bank.Account;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountStateTest {

    private static final double BALANCE = 100.0;
    private static final double AMOUNT = 20.0;
    private static final double LIMIT = 1000.0;

    private void checkTransition(String startState, String trigger, String expectedState) {
        Account account = new Account("ACC-1001", BALANCE, startState);
        account.updateStatus(trigger);
        assertEquals(expectedState, account.getStatus());
    }

    //1.State transition matrix tests (ST01 - ST18)
    @Test
    void testTransitionsFromUnverified() {
        checkTransition("Unverified", "Verify", "Verified");          // ST01
        checkTransition("Unverified", "AdminAction", "Closed");       // ST02
        checkTransition("Unverified", "Violation", "Unverified");     // ST03
        checkTransition("Unverified", "Appeal", "Unverified");        // ST04
    }

    @Test
    void testTransitionsFromVerified() {
        checkTransition("Verified", "Verify", "Verified");            // ST05
        checkTransition("Verified", "Violation", "Suspended");        // ST06
        checkTransition("Verified", "AdminAction", "Closed");         // ST07
        checkTransition("Verified", "Appeal", "Verified");            // ST08
    }

    @Test
    void testTransitionsFromSuspended() {
        checkTransition("Suspended", "Verify", "Suspended");          // ST09
        checkTransition("Suspended", "Violation", "Suspended");       // ST10
        checkTransition("Suspended", "AdminAction", "Closed");        // ST11
        checkTransition("Suspended", "Appeal", "Verified");           // ST12
    }

    @Test
    void testTransitionsFromClosed() {
        checkTransition("Closed", "Verify", "Closed");                // ST13
        checkTransition("Closed", "Violation", "Closed");             // ST14
        checkTransition("Closed", "AdminAction", "Closed");           // ST15
        checkTransition("Closed", "Appeal", "Closed");                // ST16
    }

    @Test
    void testUnknownEventDoesNotChangeState() {
        checkTransition("Verified", "UnknownEvent", "Verified");      // ST17
    }

    @Test
    void testClosedAccountCannotBeReopenedBySetStatus() {             // ST18
        Account account = new Account("ACC-1001", BALANCE, "Closed");
        account.setStatus("Verified");
        assertEquals("Closed", account.getStatus());
    }

    //2.State, event, and transition coverage paths (CV01 - CV03)

    @Test
    void testStateCoverageAllFourStates() {                           // CV01
        Account account = new Account("ACC-1001", BALANCE, "Unverified");
        assertEquals("Unverified", account.getStatus());

        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());

        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());

        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void testEventCoverageAllFourTriggers() {                         // CV02
        Account account = new Account("ACC-1001", BALANCE, "Unverified");

        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());

        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());

        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());

        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void testTransitionCoverageCloseFromUnverified() {                // CV03
        Account account = new Account("ACC-1001", BALANCE, "Unverified");

        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());

        account.updateStatus("Appeal");
        assertEquals("Closed", account.getStatus());
    }

    //3.State-dependent transaction tests (TX01 - TX12)

    @Test
    void testDepositWhenUnverified() {                                // TX01 (DEF-01)
        Account account = new Account("ACC-1001", BALANCE, "Unverified");
        assertFalse(account.deposit(AMOUNT));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    void testDepositWhenVerified() {                                  // TX02
        Account account = new Account("ACC-1001", BALANCE, "Verified");
        assertTrue(account.deposit(AMOUNT));
        assertEquals(120.0, account.getBalance());
    }

    @Test
    void testDepositWhenClosed() {                                    // TX03
        Account account = new Account("ACC-1001", BALANCE, "Closed");
        assertFalse(account.deposit(AMOUNT));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    void testWithdrawWhenUnverified() {                               // TX04 (DEF-02)
        Account account = new Account("ACC-1001", BALANCE, "Unverified");
        assertFalse(account.withdraw(AMOUNT));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    void testWithdrawWhenVerified() {                                 // TX05
        Account account = new Account("ACC-1001", BALANCE, "Verified");
        assertTrue(account.withdraw(AMOUNT));
        assertEquals(80.0, account.getBalance());
    }

    @Test
    void testWithdrawWhenSuspended() {                                // TX06
        Account account = new Account("ACC-1001", BALANCE, "Suspended");
        assertFalse(account.withdraw(AMOUNT));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    void testWithdrawWhenClosed() {                                   // TX07
        Account account = new Account("ACC-1001", BALANCE, "Closed");
        assertFalse(account.withdraw(AMOUNT));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    void testTransferWhenVerified() {                                 // TX08
        Account source = new Account("ACC-1001", BALANCE, "Verified");
        Account target = new Account("ACC-1002", BALANCE, "Verified");

        assertTrue(source.transfer(target, AMOUNT, LIMIT));
        assertEquals(80.0, source.getBalance());
        assertEquals(120.0, target.getBalance());
    }

    @Test
    void testTransferWhenSuspended() {                                // TX09
        Account source = new Account("ACC-1001", BALANCE, "Suspended");
        Account target = new Account("ACC-1002", BALANCE, "Verified");

        assertFalse(source.transfer(target, AMOUNT, LIMIT));
        assertEquals(100.0, source.getBalance());
        assertEquals(100.0, target.getBalance());
    }

    @Test
    void testTransferWhenClosed() {                                   // TX10
        Account source = new Account("ACC-1001", BALANCE, "Closed");
        Account target = new Account("ACC-1002", BALANCE, "Verified");

        assertFalse(source.transfer(target, AMOUNT, LIMIT));
        assertEquals(100.0, source.getBalance());
        assertEquals(100.0, target.getBalance());
    }

    @Test
    void testTransferToClosedTarget() {                               // TX11
        Account source = new Account("ACC-1001", BALANCE, "Verified");
        Account target = new Account("ACC-1002", BALANCE, "Closed");

        assertFalse(source.transfer(target, AMOUNT, LIMIT));
        assertEquals(100.0, source.getBalance());
        assertEquals(100.0, target.getBalance());
    }

    @Test
    void testSuspensionBlocksWithdrawAndAppealRestoresIt() {          // TX12
        Account account = new Account("ACC-1001", BALANCE, "Verified");

        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
        assertFalse(account.withdraw(AMOUNT));
        assertEquals(100.0, account.getBalance());

        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());
        assertTrue(account.withdraw(AMOUNT));
        assertEquals(80.0, account.getBalance());
    }
}
