package com.bank.whitebox;

import com.bank.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountWhiteBoxTest {

    // ==================== deposit(double amount) ====================

    // Covers Branch [deposit]: status.equals("Closed") == true (short-circuit) -> Path N1->N2(T)->N4->N7
    @Test
    @DisplayName("deposit: Closed account returns false and leaves balance unchanged")
    void testDeposit_ClosedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Closed");
        boolean result = account.deposit(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [deposit]: status.equals("Closed") == false, amount <= 0 == true (negative) -> Path N1->N2(F)->N3(T)->N4->N7
    @Test
    @DisplayName("deposit: Negative amount on Verified account returns false and leaves balance unchanged")
    void testDeposit_NegativeAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.deposit(-50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [deposit]: status.equals("Closed") == false, amount <= 0 == true (zero boundary) -> Path N1->N2(F)->N3(T)->N4->N7
    @Test
    @DisplayName("deposit: Zero amount on Verified account returns false and leaves balance unchanged")
    void testDeposit_ZeroAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.deposit(0.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [deposit]: status.equals("Closed") == false, amount <= 0 == false -> Path N1->N2(F)->N3(F)->N5->N6->N7
    @Test
    @DisplayName("deposit: Positive amount on Verified account returns true and increases balance")
    void testDeposit_VerifiedPositiveAmount_ReturnsTrue() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.deposit(50.0);
        assertTrue(result);
        assertEquals(150.0, account.getBalance());
    }

    // Follows state-diagram view-only assumption (TX13): Suspended account deposit should be blocked
    @Test
    @DisplayName("deposit: Positive amount on Suspended account returns false and leaves balance unchanged (TX13)")
    void testDeposit_SuspendedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Suspended");
        boolean result = account.deposit(25.0);
        assertAll("TX13 Suspended deposit",
                () -> assertFalse(result),
                () -> assertEquals(100.0, account.getBalance()));
    }

    // Follows state-diagram assumption (TX01): Unverified account cannot deposit
    @Test
    @DisplayName("deposit: Positive amount on Unverified account returns false and leaves balance unchanged (TX01)")
    void testDeposit_UnverifiedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Unverified");
        boolean result = account.deposit(50.0);
        assertAll("TX01 Unverified deposit",
                () -> assertFalse(result),
                () -> assertEquals(100.0, account.getBalance()));
    }

    // ==================== withdraw(double amount) ====================

    // Covers Branch [withdraw]: status.equals("Closed") == true (short-circuit) -> Path N1->N2(T)->N6->N9
    @Test
    @DisplayName("withdraw: Closed account returns false and leaves balance unchanged")
    void testWithdraw_ClosedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Closed");
        boolean result = account.withdraw(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [withdraw]: status.equals("Closed") == false, status.equals("Suspended") == true (short-circuit) -> Path N1->N2(F)->N3(T)->N6->N9
    @Test
    @DisplayName("withdraw: Suspended account returns false and leaves balance unchanged")
    void testWithdraw_SuspendedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Suspended");
        boolean result = account.withdraw(50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount <= 0 == true (negative) -> Path N1->N2(F)->N3(F)->N4(T)->N6->N9
    @Test
    @DisplayName("withdraw: Negative amount on Verified account returns false and leaves balance unchanged")
    void testWithdraw_NegativeAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(-50.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount <= 0 == true (zero boundary) -> Path N1->N2(F)->N3(F)->N4(T)->N6->N9
    @Test
    @DisplayName("withdraw: Zero amount on Verified account returns false and leaves balance unchanged")
    void testWithdraw_ZeroAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(0.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount <= 0 == false, amount > balance == true (overdraft) -> Path N1->N2(F)->N3(F)->N4(F)->N5(T)->N6->N9
    @Test
    @DisplayName("withdraw: Amount exceeding balance on Verified account returns false and leaves balance unchanged")
    void testWithdraw_OverdraftAmount_ReturnsFalse() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(150.0);
        assertFalse(result);
        assertEquals(100.0, account.getBalance());
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount <= 0 == false, amount > balance == false (amount < balance) -> Path N1->N2(F)->N3(F)->N4(F)->N5(F)->N7->N8->N9
    @Test
    @DisplayName("withdraw: Valid amount less than balance on Verified account returns true and decreases balance")
    void testWithdraw_VerifiedValidAmount_ReturnsTrue() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(40.0);
        assertTrue(result);
        assertEquals(60.0, account.getBalance());
    }

    // Covers Branch [withdraw]: Closed == false, Suspended == false, amount <= 0 == false, amount > balance == false (exact boundary amount == balance) -> Path N1->N2(F)->N3(F)->N4(F)->N5(F)->N7->N8->N9
    @Test
    @DisplayName("withdraw: Exact balance amount on Verified account returns true and sets balance to zero")
    void testWithdraw_ExactBalanceBoundary_ReturnsTrue() {
        Account account = new Account(100.0, "Verified");
        boolean result = account.withdraw(100.0);
        assertTrue(result);
        assertEquals(0.0, account.getBalance());
    }

    // Follows state-diagram assumption (TX04): Unverified account cannot withdraw
    @Test
    @DisplayName("withdraw: Positive amount on Unverified account returns false and leaves balance unchanged (TX04)")
    void testWithdraw_UnverifiedAccount_ReturnsFalse() {
        Account account = new Account(100.0, "Unverified");
        boolean result = account.withdraw(50.0);
        assertAll("TX04 Unverified withdrawal",
                () -> assertFalse(result),
                () -> assertEquals(100.0, account.getBalance()));
    }

    // ==================== transfer(Account targetAccount, double amount, double transferLimit) ====================

    // Covers Branch [transfer line 40]: source status.equals("Closed") == true (short-circuit)
    @Test
    @DisplayName("transfer: Closed source account returns false and leaves balances unchanged")
    void testTransfer_ClosedSourceAccount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Closed");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        assertFalse(source.transfer(target, 50.0, 200.0));
        assertEquals(200.0, source.getBalance());
        assertEquals(50.0, target.getBalance());
    }

    // Covers Branch [transfer line 40]: source status.equals("Closed") == false, status.equals("Suspended") == true
    @Test
    @DisplayName("transfer: Suspended source account returns false and leaves balances unchanged")
    void testTransfer_SuspendedSourceAccount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Suspended");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        assertFalse(source.transfer(target, 50.0, 200.0));
        assertEquals(200.0, source.getBalance());
        assertEquals(50.0, target.getBalance());
    }

    // Covers Branch [transfer line 43]: amount <= 0 == true (negative, short-circuit)
    @Test
    @DisplayName("transfer: Negative amount returns false and leaves balances unchanged")
    void testTransfer_NegativeAmount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Verified");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        assertFalse(source.transfer(target, -10.0, 200.0));
        assertEquals(200.0, source.getBalance());
        assertEquals(50.0, target.getBalance());
    }

    // Covers Branch [transfer line 43]: amount <= 0 == true (zero boundary, short-circuit)
    @Test
    @DisplayName("transfer: Zero amount returns false and leaves balances unchanged")
    void testTransfer_ZeroAmount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Verified");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        assertFalse(source.transfer(target, 0.0, 200.0));
        assertEquals(200.0, source.getBalance());
        assertEquals(50.0, target.getBalance());
    }

    // Covers Branch [transfer line 43]: amount <= 0 == false, amount > transferLimit == true (short-circuit)
    @Test
    @DisplayName("transfer: Amount exceeding transfer limit returns false and leaves balances unchanged")
    void testTransfer_ExceedsTransferLimit_ReturnsFalse() {
        Account source = new Account("ACC-1001", 500.0, "Verified");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        assertFalse(source.transfer(target, 250.0, 200.0));
        assertEquals(500.0, source.getBalance());
        assertEquals(50.0, target.getBalance());
    }

    // Covers Branch [transfer line 43]: amount <= 0 == false, amount > transferLimit == false, amount > balance == true
    @Test
    @DisplayName("transfer: Amount exceeding balance returns false and leaves balances unchanged")
    void testTransfer_ExceedsBalance_ReturnsFalse() {
        Account source = new Account("ACC-1001", 100.0, "Verified");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        assertFalse(source.transfer(target, 150.0, 500.0));
        assertEquals(100.0, source.getBalance());
        assertEquals(50.0, target.getBalance());
    }

    // Covers Branch [transfer line 46]: targetAccount == null (short-circuit)
    @Test
    @DisplayName("transfer: Null target account returns false and leaves source balance unchanged")
    void testTransfer_NullTargetAccount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Verified");
        assertFalse(source.transfer(null, 50.0, 200.0));
        assertEquals(200.0, source.getBalance());
    }

    // Covers Branch [transfer line 46]: targetAccount != null, targetAccount.getStatus().equals("Closed") == true
    @Test
    @DisplayName("transfer: Closed target account returns false and leaves balances unchanged")
    void testTransfer_ClosedTargetAccount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Verified");
        Account target = new Account("ACC-1002", 50.0, "Closed");
        assertFalse(source.transfer(target, 50.0, 200.0));
        assertEquals(200.0, source.getBalance());
        assertEquals(50.0, target.getBalance());
    }

    // Covers Branch [transfer lines 40,43,46]: all guard checks false -> executes transfer
    @Test
    @DisplayName("transfer: Valid transfer moves funds from source to target and returns true")
    void testTransfer_ValidAmount_ReturnsTrue() {
        Account source = new Account("ACC-1001", 200.0, "Verified");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        assertTrue(source.transfer(target, 75.0, 200.0));
        assertEquals(125.0, source.getBalance());
        assertEquals(125.0, target.getBalance());
    }

    // Covers Branch [transfer line 43]: exact boundary amount == transferLimit && amount == balance -> returns true
    @Test
    @DisplayName("transfer: Amount equal to transfer limit and balance succeeds")
    void testTransfer_ExactLimitAndBalanceBoundary_ReturnsTrue() {
        Account source = new Account("ACC-1001", 100.0, "Verified");
        Account target = new Account("ACC-1002", 0.0, "Verified");
        assertTrue(source.transfer(target, 100.0, 100.0));
        assertEquals(0.0, source.getBalance());
        assertEquals(100.0, target.getBalance());
    }

    // Follows state-diagram assumption (TX14): Unverified account cannot send transfers
    @Test
    @DisplayName("transfer: Unverified source account returns false and leaves balances unchanged (TX14)")
    void testTransfer_UnverifiedSourceAccount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Unverified");
        Account target = new Account("ACC-1002", 50.0, "Verified");
        boolean result = source.transfer(target, 50.0, 200.0);
        assertAll("TX14 Unverified source transfer",
                () -> assertFalse(result),
                () -> assertEquals(200.0, source.getBalance()),
                () -> assertEquals(50.0, target.getBalance()));
    }

    // Follows state-diagram assumption (TX15): Unverified account cannot receive transfers
    @Test
    @DisplayName("transfer: Unverified target account returns false and leaves balances unchanged (TX15)")
    void testTransfer_UnverifiedTargetAccount_ReturnsFalse() {
        Account source = new Account("ACC-1001", 200.0, "Verified");
        Account target = new Account("ACC-1002", 50.0, "Unverified");
        boolean result = source.transfer(target, 50.0, 200.0);
        assertAll("TX15 Unverified target transfer",
                () -> assertFalse(result),
                () -> assertEquals(200.0, source.getBalance()),
                () -> assertEquals(50.0, target.getBalance()));
    }

    // ==================== updateStatus(String trigger) ====================

    // Covers Branch [updateStatus line 57-58]: case "Verify", status == "Unverified" (True)
    @Test
    @DisplayName("updateStatus: Verify on Unverified account transitions to Verified")
    void testUpdateStatus_VerifyFromUnverified_TransitionsToVerified() {
        Account account = new Account("ACC-2001", 100.0, "Unverified");
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
    }

    // Covers Branch [updateStatus line 57-58]: case "Verify", status == "Unverified" (False)
    @Test
    @DisplayName("updateStatus: Verify on Verified account leaves status unchanged")
    void testUpdateStatus_VerifyFromVerified_RemainsUnchanged() {
        Account account = new Account("ACC-2002", 100.0, "Verified");
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
    }

    // Covers Branch [updateStatus line 60-61]: case "Violation", status == "Verified" (True)
    @Test
    @DisplayName("updateStatus: Violation on Verified account transitions to Suspended")
    void testUpdateStatus_ViolationFromVerified_TransitionsToSuspended() {
        Account account = new Account("ACC-2003", 100.0, "Verified");
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
    }

    // Covers Branch [updateStatus line 60-61]: case "Violation", status == "Verified" (False)
    @Test
    @DisplayName("updateStatus: Violation on Unverified account leaves status unchanged")
    void testUpdateStatus_ViolationFromUnverified_RemainsUnchanged() {
        Account account = new Account("ACC-2004", 100.0, "Unverified");
        account.updateStatus("Violation");
        assertEquals("Unverified", account.getStatus());
    }

    // Covers Branch [updateStatus line 63-64]: case "AdminAction"
    @Test
    @DisplayName("updateStatus: AdminAction transitions account to Closed")
    void testUpdateStatus_AdminAction_TransitionsToClosed() {
        Account account = new Account("ACC-2005", 100.0, "Verified");
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }

    // Covers Branch [updateStatus line 66-67]: case "Appeal", status == "Suspended" (True)
    @Test
    @DisplayName("updateStatus: Appeal on Suspended account transitions to Verified")
    void testUpdateStatus_AppealFromSuspended_TransitionsToVerified() {
        Account account = new Account("ACC-2006", 100.0, "Suspended");
        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());
    }

    // Covers Branch [updateStatus line 66-67]: case "Appeal", status == "Suspended" (False)
    @Test
    @DisplayName("updateStatus: Appeal on Closed account leaves status unchanged")
    void testUpdateStatus_AppealFromClosed_RemainsUnchanged() {
        Account account = new Account("ACC-2007", 100.0, "Closed");
        account.updateStatus("Appeal");
        assertEquals("Closed", account.getStatus());
    }

    // Covers Branch [updateStatus line 69-71]: default branch (invalid trigger)
    @Test
    @DisplayName("updateStatus: Invalid trigger leaves status unchanged")
    void testUpdateStatus_InvalidTrigger_RemainsUnchanged() {
        Account account = new Account("ACC-2008", 100.0, "Verified");
        account.updateStatus("InvalidTrigger");
        assertEquals("Verified", account.getStatus());
    }

    // ==================== Constructors, Getters & Setters ====================

    // Covers Account(String, double, String), Account(double, String), getAccountNumber(), setStatus(), getStatus()
    @Test
    @DisplayName("constructors/getters/setters: Account number and status accessors work properly")
    void testAccountNumberAndSetStatus() {
        Account custom = new Account("ACC-1234", 500.0, "Unverified");
        assertEquals("ACC-1234", custom.getAccountNumber());

        Account defaultAcc = new Account(100.0, "Verified");
        assertEquals("ACC-0000", defaultAcc.getAccountNumber());

        defaultAcc.setStatus("Suspended");
        assertEquals("Suspended", defaultAcc.getStatus());
    }

    // ==================== setStatus Illegal Transitions (ST18–ST19) ====================

    // Follows state-diagram assumption (ST18): Closed account cannot be reopened directly via setStatus
    @Test
    @DisplayName("setStatus: Closed account cannot be reopened to Verified (ST18)")
    void testSetStatus_ClosedCannotReopen_RemainsClosed() {
        Account account = new Account("ACC-3001", 100.0, "Closed");
        account.setStatus("Verified");
        assertEquals("Closed", account.getStatus());
    }

    // Follows state-diagram assumption (ST19): Unverified account cannot jump directly to Suspended via setStatus
    @Test
    @DisplayName("setStatus: Unverified account cannot be set directly to Suspended (ST19)")
    void testSetStatus_UnverifiedCannotSuspend_RemainsUnverified() {
        Account account = new Account("ACC-3002", 100.0, "Unverified");
        account.setStatus("Suspended");
        assertEquals("Unverified", account.getStatus());
    }

    // ==================== State-Diagram Guard Conditions (GC01–GC07) ====================

    @Test
    @DisplayName("constructor: Blank account number throws IllegalArgumentException (GC01)")
    void testConstructor_BlankAccountNumber_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account("", 100.0, "Unverified"),
                "GC01: A blank account number should be rejected");
    }

    @Test
    @DisplayName("updateStatus: Verify without KYC approval remains Unverified (GC02)")
    void testUpdateStatus_VerifyWithoutKycApproval_RemainsUnverified() {
        Account account = new Account("ACC-1001", 100.0, "Unverified");
        account.updateStatus("Verify");
        assertEquals("Unverified", account.getStatus(), "GC02: No KYC approval supplied");
    }

    @Test
    @DisplayName("updateStatus: AdminAction on Unverified without reason remains Unverified (GC03)")
    void testUpdateStatus_AdminActionFromUnverifiedWithoutReason_RemainsUnverified() {
        Account account = new Account("ACC-1001", 100.0, "Unverified");
        account.updateStatus("AdminAction");
        assertEquals("Unverified", account.getStatus(), "GC03: No rejection reason supplied");
    }

    @Test
    @DisplayName("updateStatus: Violation on Verified without evidence remains Verified (GC04)")
    void testUpdateStatus_ViolationWithoutEvidence_RemainsVerified() {
        Account account = new Account("ACC-1001", 100.0, "Verified");
        account.updateStatus("Violation");
        assertEquals("Verified", account.getStatus(), "GC04: No fraud or violation evidence supplied");
    }

    @Test
    @DisplayName("updateStatus: AdminAction on Verified without reason remains Verified (GC05)")
    void testUpdateStatus_AdminActionFromVerifiedWithoutReason_RemainsVerified() {
        Account account = new Account("ACC-1001", 100.0, "Verified");
        account.updateStatus("AdminAction");
        assertEquals("Verified", account.getStatus(), "GC05: No closure reason supplied");
    }

    @Test
    @DisplayName("updateStatus: Appeal on Suspended without approval remains Suspended (GC06)")
    void testUpdateStatus_AppealWithoutApproval_RemainsSuspended() {
        Account account = new Account("ACC-1001", 100.0, "Suspended");
        account.updateStatus("Appeal");
        assertEquals("Suspended", account.getStatus(), "GC06: No appeal approval or payment supplied");
    }

    @Test
    @DisplayName("updateStatus: AdminAction on Suspended without reason remains Suspended (GC07)")
    void testUpdateStatus_AdminActionFromSuspendedWithoutReason_RemainsSuspended() {
        Account account = new Account("ACC-1001", 100.0, "Suspended");
        account.updateStatus("AdminAction");
        assertEquals("Suspended", account.getStatus(), "GC07: No unresolved violation or ban supplied");
    }
}
