package com.bank.whitebox;

import com.bank.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountWhiteBoxTest {

    private static final double DELTA = 0.0001;

    // ==================== deposit(double amount) ====================

    // Covers Branch [deposit]: status.equals("Closed") == true (short-circuit) -> Path N1->N2(T)->N4->N7
    @Test
    @DisplayName("deposit: Closed account returns false and leaves balance unchanged")
    void testDeposit_ClosedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Closed");
        boolean result = account.deposit(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // Covers Branch [deposit]: status.equals("Closed") == false, amount <= 0 == true (negative) -> Path N1->N2(F)->N3(T)->N4->N7
    @Test
    @DisplayName("deposit: Negative amount on Verified account returns false and leaves balance unchanged")
    void testDeposit_NegativeAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.deposit(-50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // Covers Branch [deposit]: status.equals("Closed") == false, amount <= 0 == true (zero boundary) -> Path N1->N2(F)->N3(T)->N4->N7
    @Test
    @DisplayName("deposit: Zero amount on Verified account returns false and leaves balance unchanged")
    void testDeposit_ZeroAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.deposit(0.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // Covers Branch [deposit]: status.equals("Closed") == false, amount <= 0 == false -> Path N1->N2(F)->N3(F)->N5->N6->N7
    @Test
    @DisplayName("deposit: Positive amount on Verified account returns true and increases balance")
    void testDeposit_VerifiedPositiveAmount_ReturnsTrue() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.deposit(50.0);
        assertTrue(result);
        assertEquals(150.0, account.getBalance(), DELTA);
    }

    // Covers Branch [deposit]: status == "Suspended" (not Closed), amount > 0 -> Path N1->N2(F)->N3(F)->N5->N6->N7
    @Test
    @DisplayName("deposit: Positive amount on Suspended account returns true and increases balance")
    void testDeposit_SuspendedPositiveAmount_ReturnsTrue() {
        Account account = new Account(100.0, "Suspended");
        boolean result = account.deposit(25.0);
        assertTrue(result);
        assertEquals(125.0, account.getBalance(), DELTA);
    }

    // ==================== withdraw(double amount) ====================

    // Covers Branch [withdraw]: status.equals("Closed") == true (short-circuit) -> Path N1->N2(T)->N5->N8
    @Test
    @DisplayName("withdraw: Closed account returns false and leaves balance unchanged")
    void testWithdraw_ClosedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Closed");
        boolean result = account.withdraw(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // Covers Branch [withdraw]: status.equals("Closed") == false, status.equals("Suspended") == true (short-circuit) -> Path N1->N2(F)->N3(T)->N5->N8
    @Test
    @DisplayName("withdraw: Suspended account returns false and leaves balance unchanged")
    void testWithdraw_SuspendedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Suspended");
        boolean result = account.withdraw(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount > balance == true (overdraft) -> Path N1->N2(F)->N3(F)->N4(T)->N5->N8
    @Test
    @DisplayName("withdraw: Amount exceeding balance on Verified account returns false and leaves balance unchanged")
    void testWithdraw_OverdraftAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(150.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance(), DELTA);
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount > balance == false (amount < balance) -> Path N1->N2(F)->N3(F)->N4(F)->N6->N7->N8
    @Test
    @DisplayName("withdraw: Valid amount less than balance on Verified account returns true and decreases balance")
    void testWithdraw_VerifiedValidAmount_ReturnsTrue() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(40.0);
        assertTrue(result);
        assertEquals(60.0, account.getBalance(), DELTA);
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount > balance == false (exact boundary amount == balance) -> Path N1->N2(F)->N3(F)->N4(F)->N6->N7->N8
    @Test
    @DisplayName("withdraw: Exact balance amount on Verified account returns true and sets balance to zero")
    void testWithdraw_ExactBalanceBoundary_ReturnsTrue() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(100.0);
        assertTrue(result);
        assertEquals(0.0, account.getBalance(), DELTA);
    }
}
