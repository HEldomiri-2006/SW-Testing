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
        applyAndCheck(account, trigger, expectedState);
    }

    private void applyAndCheck(Account account, String trigger, String expectedState) {
        String startState = account.getStatus();
        account.updateStatus(trigger);
        assertEquals(expectedState, account.getStatus(), startState + " + " + trigger);
    }

    // ST01–ST17 check events after any required approval. ST18–ST19 call the setter directly.
    @Test
    void testTransitionsFromUnverified() {
        assertAll(
                () -> checkTransition("Unverified", "Verify", "Verified"),      // ST01
                () -> checkTransition("Unverified", "AdminAction", "Closed"),   // ST02
                () -> checkTransition("Unverified", "Violation", "Unverified"), // ST03
                () -> checkTransition("Unverified", "Appeal", "Unverified"));   // ST04
    }

    @Test
    void testTransitionsFromVerified() {
        assertAll(
                () -> checkTransition("Verified", "Verify", "Verified"),        // ST05
                () -> checkTransition("Verified", "Violation", "Suspended"),    // ST06
                () -> checkTransition("Verified", "AdminAction", "Closed"),     // ST07
                () -> checkTransition("Verified", "Appeal", "Verified"));       // ST08
    }

    @Test
    void testTransitionsFromSuspended() {
        assertAll(
                () -> checkTransition("Suspended", "Verify", "Suspended"),      // ST09
                () -> checkTransition("Suspended", "Violation", "Suspended"),   // ST10
                () -> checkTransition("Suspended", "AdminAction", "Closed"),    // ST11
                () -> checkTransition("Suspended", "Appeal", "Verified"));      // ST12
    }

    @Test
    void testTransitionsFromClosed() {
        assertAll(
                () -> checkTransition("Closed", "Verify", "Closed"),            // ST13
                () -> checkTransition("Closed", "Violation", "Closed"),         // ST14
                () -> checkTransition("Closed", "AdminAction", "Closed"),       // ST15
                () -> checkTransition("Closed", "Appeal", "Closed"));           // ST16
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

    @Test
    void testUnverifiedAccountCannotBeSuspendedBySetStatus() {        // ST19
        Account account = new Account("ACC-1001", BALANCE, "Unverified");
        account.setStatus("Suspended");
        assertEquals("Unverified", account.getStatus());
    }

    // CV01–CV03 follow a single account through each path.

    @Test
    void testStateCoverageAllFourStates() {                           // CV01
        Account account = new Account("ACC-1001", BALANCE, "Unverified");
        assertEquals("Unverified", account.getStatus());

        applyAndCheck(account, "Verify", "Verified");
        applyAndCheck(account, "Violation", "Suspended");
        applyAndCheck(account, "AdminAction", "Closed");
    }

    @Test
    void testEventCoverageAllFourTriggers() {                         // CV02
        Account account = new Account("ACC-1001", BALANCE, "Unverified");

        applyAndCheck(account, "Verify", "Verified");
        applyAndCheck(account, "Violation", "Suspended");
        applyAndCheck(account, "Appeal", "Verified");
        applyAndCheck(account, "AdminAction", "Closed");
    }

    @Test
    void testTransitionCoverageAllSixTransitions() {                  // CV03
        assertAll("CV03 - all transitions after registration",
                () -> {
                    // P1: verify, suspend, reinstate, then close (T2, T4, T6, T5)
                    Account p1 = new Account("ACC-1001", BALANCE, "Unverified");
                    applyAndCheck(p1, "Verify", "Verified");
                    applyAndCheck(p1, "Violation", "Suspended");
                    applyAndCheck(p1, "Appeal", "Verified");
                    applyAndCheck(p1, "AdminAction", "Closed");
                },
                () -> {
                    // P2: reject during onboarding (T3)
                    Account p2 = new Account("ACC-1002", BALANCE, "Unverified");
                    applyAndCheck(p2, "AdminAction", "Closed");
                },
                () -> {
                    // P3: verify, suspend, then close permanently (T2, T4, T7)
                    Account p3 = new Account("ACC-1003", BALANCE, "Unverified");
                    applyAndCheck(p3, "Verify", "Verified");
                    applyAndCheck(p3, "Violation", "Suspended");
                    applyAndCheck(p3, "AdminAction", "Closed");
                });
    }

    // TX01–TX15 check transaction permissions and balances.

    @Test
    void testDepositWhenUnverified() {                                // TX01 (DEF-01)
        Account account = new Account("ACC-1001", BALANCE, "Unverified");
        boolean accepted = account.deposit(AMOUNT);

        assertAll("TX01 (DEF-01) Unverified deposit",
                () -> assertFalse(accepted, "Deposit accepted"),
                () -> assertEquals(BALANCE, account.getBalance(), "Balance after deposit"));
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
        boolean accepted = account.withdraw(AMOUNT);

        assertAll("TX04 (DEF-02) Unverified withdrawal",
                () -> assertFalse(accepted, "Withdrawal accepted"),
                () -> assertEquals(BALANCE, account.getBalance(), "Balance after withdrawal"));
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
        checkBlockedTransfer(source, target);
    }

    @Test
    void testTransferWhenClosed() {                                   // TX10
        Account source = new Account("ACC-1001", BALANCE, "Closed");
        Account target = new Account("ACC-1002", BALANCE, "Verified");
        checkBlockedTransfer(source, target);
    }

    @Test
    void testTransferToClosedTarget() {                               // TX11
        Account source = new Account("ACC-1001", BALANCE, "Verified");
        Account target = new Account("ACC-1002", BALANCE, "Closed");
        checkBlockedTransfer(source, target);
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

    // TX13 interprets "view-only" as blocking deposits during suspension.
    @Test
    void testDepositWhenSuspended() {                                // TX13
        Account account = new Account("ACC-1001", BALANCE, "Suspended");
        boolean accepted = account.deposit(AMOUNT);

        assertAll("TX13 Suspended deposit",
                () -> assertFalse(accepted, "Deposit accepted"),
                () -> assertEquals(BALANCE, account.getBalance(), "Balance after deposit"));
    }

    // TX14 and TX15 assume the Unverified withdrawal and deposit rules extend to transfers.
    @Test
    void testTransferFromUnverified() {                              // TX14
        Account source = new Account("ACC-1001", BALANCE, "Unverified");
        Account target = new Account("ACC-1002", BALANCE, "Verified");
        checkBlockedTransfer(source, target);
    }

    @Test
    void testTransferToUnverified() {                                // TX15
        Account source = new Account("ACC-1001", BALANCE, "Verified");
        Account target = new Account("ACC-1002", BALANCE, "Unverified");
        checkBlockedTransfer(source, target);
    }

    private void checkBlockedTransfer(Account source, Account target) {
        boolean accepted = source.transfer(target, AMOUNT, LIMIT);

        assertAll(source.getStatus() + " to " + target.getStatus(),
                () -> assertFalse(accepted, "Transfer accepted"),
                () -> assertEquals(BALANCE, source.getBalance(), "Sender balance"),
                () -> assertEquals(BALANCE, target.getBalance(), "Recipient balance"));
    }
}
