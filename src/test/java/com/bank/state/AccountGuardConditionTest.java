package com.bank.state;

import com.bank.Account;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountGuardConditionTest {

    @Test
    void gc01_rejectBlankAccountNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account("", 100.0, "Unverified"),
                "GC01: A blank account number should be rejected");
    }

    @Test
    void gc02_verifyRequiresKycApproval() {
        Account account = new Account("ACC-1001", 100.0, "Unverified");
        account.updateStatus("Verify");
        assertEquals("Unverified", account.getStatus(), "GC02: No KYC approval supplied");
    }

    @Test
    void gc03_rejectionRequiresInvalidDocumentsOrTimeout() {
        Account account = new Account("ACC-1001", 100.0, "Unverified");
        account.updateStatus("AdminAction");
        assertEquals("Unverified", account.getStatus(), "GC03: No rejection reason supplied");
    }

    @Test
    void gc04_suspensionRequiresViolationEvidence() {
        Account account = new Account("ACC-1001", 100.0, "Verified");
        account.updateStatus("Violation");
        assertEquals("Verified", account.getStatus(), "GC04: No fraud or violation evidence supplied");
    }

    @Test
    void gc05_closureRequiresClientRequestOrComplianceReason() {
        Account account = new Account("ACC-1001", 100.0, "Verified");
        account.updateStatus("AdminAction");
        assertEquals("Verified", account.getStatus(), "GC05: No closure reason supplied");
    }

    @Test
    void gc06_appealRequiresApprovalAndPayment() {
        Account account = new Account("ACC-1001", 100.0, "Suspended");
        account.updateStatus("Appeal");
        assertEquals("Suspended", account.getStatus(), "GC06: No appeal approval or payment supplied");
    }

    @Test
    void gc07_permanentClosureRequiresUnresolvedViolationOrBan() {
        Account account = new Account("ACC-1001", 100.0, "Suspended");
        account.updateStatus("AdminAction");
        assertEquals("Suspended", account.getStatus(), "GC07: No unresolved violation or ban supplied");
    }
}
