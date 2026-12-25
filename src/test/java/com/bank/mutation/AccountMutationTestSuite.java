package com.bank.mutation;

import com.bank.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountMutationTestSuite {

    private static final double DELTA = 0.0001;

    // MT01: Valid deposit on Verified account
    @Test
    @DisplayName("MT01: Valid deposit increases balance and returns true")
    void testValidDeposit_VerifiedAccount() {
        Account account = new Account("ACC-1001", 100.0, "Verified");
        boolean result = account.deposit(50.0);
        assertTrue(result);
        assertEquals(150.0, account.getBalance(), DELTA);
    }

    // MT02: Valid withdrawal on Verified account
    @Test
    @DisplayName("MT02: Valid withdrawal decreases balance and returns true")
    void testValidWithdrawal_VerifiedAccount() {
        Account account = new Account("ACC-1002", 100.0, "Verified");
        boolean result = account.withdraw(40.0);
        assertTrue(result);
        assertEquals(60.0, account.getBalance(), DELTA);
    }

    // MT03: Zero deposit on Verified account
    @Test
    @DisplayName("MT03: Zero deposit returns false and keeps balance unchanged")
    void testZeroDeposit_VerifiedAccount() {
        Account account = new Account("ACC-1003", 100.0, "Verified");
        boolean result = account.deposit(0.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT04: Negative deposit on Verified account
    @Test
    @DisplayName("MT04: Negative deposit returns false and keeps balance unchanged")
    void testNegativeDeposit_VerifiedAccount() {
        Account account = new Account("ACC-1004", 100.0, "Verified");
        boolean result = account.deposit(-50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT05: Withdrawal greater than available balance
    @Test
    @DisplayName("MT05: Withdrawal exceeding balance returns false and keeps balance unchanged")
    void testWithdrawalGreaterThanBalance_VerifiedAccount() {
        Account account = new Account("ACC-1005", 100.0, "Verified");
        boolean result = account.withdraw(150.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT06: Withdrawal from Suspended account
    @Test
    @DisplayName("MT06: Withdrawal from Suspended account returns false and keeps balance unchanged")
    void testWithdrawal_SuspendedAccount() {
        Account account = new Account("ACC-1006", 100.0, "Suspended");
        boolean result = account.withdraw(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT07: Deposit into Closed account
    @Test
    @DisplayName("MT07: Deposit into Closed account returns false and keeps balance unchanged")
    void testDeposit_ClosedAccount() {
        Account account = new Account("ACC-1007", 100.0, "Closed");
        boolean result = account.deposit(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT08: Withdrawal from Closed account
    @Test
    @DisplayName("MT08: Withdrawal from Closed account returns false and keeps balance unchanged")
    void testWithdrawal_ClosedAccount() {
        Account account = new Account("ACC-1008", 100.0, "Closed");
        boolean result = account.withdraw(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT09: Withdrawal equal to exact available balance
    @Test
    @DisplayName("MT09: Withdrawal equal to balance succeeds and leaves balance at zero")
    void testWithdrawalEqualToBalance_VerifiedAccount() {
        Account account = new Account("ACC-1009", 100.0, "Verified");
        boolean result = account.withdraw(100.0);
        assertTrue(result);
        assertEquals(0.0, account.getBalance(), DELTA);
    }

    // MT10: Zero withdrawal on Verified account
    @Test
    @DisplayName("MT10: Zero withdrawal returns false and keeps balance unchanged")
    void testZeroWithdrawal_VerifiedAccount() {
        Account account = new Account("ACC-1010", 100.0, "Verified");
        boolean result = account.withdraw(0.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT11: Negative withdrawal on Verified account
    @Test
    @DisplayName("MT11: Negative withdrawal returns false and keeps balance unchanged")
    void testNegativeWithdrawal_VerifiedAccount() {
        Account account = new Account("ACC-1011", 100.0, "Verified");
        boolean result = account.withdraw(-50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // MT12: Sequential deposit and withdrawal operations verifying balance after each step
    @Test
    @DisplayName("MT12: Sequential operations keep balance accurate after every call")
    void testSequentialOperations_BalanceVerifiedAfterEachStep() {
        Account account = new Account("ACC-1012", 200.0, "Verified");

        assertTrue(account.deposit(100.0));
        assertEquals(300.0, account.getBalance(), DELTA);

        assertTrue(account.withdraw(120.0));
        assertEquals(180.0, account.getBalance(), DELTA);

        assertFalse(account.withdraw(200.0));
        assertEquals(180.0, account.getBalance(), DELTA);
    }
}
