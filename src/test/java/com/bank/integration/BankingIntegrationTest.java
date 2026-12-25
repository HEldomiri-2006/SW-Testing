package com.bank.integration;

import com.bank.Account;
import com.bank.AccountService;
import com.bank.ClientController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Banking Integration Tests (Aligned with INTEGRATION_TEST_PLAN.md: INT-01 to INT-23)")
class BankingIntegrationTest {

    // =========================================================================
    // MANUAL WRITTEN MOCKS (Plain Java — no Mockito framework)
    // Stub configurable return values AND record every call count & argument.
    // =========================================================================

    static class MockAccountService extends AccountService {
        boolean depositResult = true;
        boolean withdrawalResult = true;
        final Map<String, Account> stubbedAccounts = new HashMap<>();

        int depositCallCount = 0;
        String lastDepositAccount;
        double lastDepositAmount;

        int withdrawalCallCount = 0;
        String lastWithdrawalAccount;
        double lastWithdrawalAmount;

        int findAccountCallCount = 0;
        final List<String> requestedAccountNumbers = new ArrayList<>();

        void stubAccount(String accountNumber, Account account) {
            stubbedAccounts.put(accountNumber, account);
        }

        @Override
        public boolean processDeposit(String accountNumber, double amount) {
            depositCallCount++;
            lastDepositAccount = accountNumber;
            lastDepositAmount = amount;
            return depositResult;
        }

        @Override
        public boolean processWithdrawal(String accountNumber, double amount) {
            withdrawalCallCount++;
            lastWithdrawalAccount = accountNumber;
            lastWithdrawalAmount = amount;
            return withdrawalResult;
        }

        @Override
        public Account findAccount(String accountNumber) {
            findAccountCallCount++;
            requestedAccountNumbers.add(accountNumber);
            return stubbedAccounts.get(accountNumber);
        }
    }

    static class MockAccount extends Account {
        boolean transferResult = true;

        int transferCallCount = 0;
        Account lastTransferTarget;
        double lastTransferAmount;
        double lastTransferLimit;

        MockAccount(String accountNumber, double initialBalance, String initialStatus) {
            super(accountNumber, initialBalance, initialStatus);
        }

        @Override
        public boolean transfer(Account targetAccount, double amount, double transferLimit) {
            transferCallCount++;
            lastTransferTarget = targetAccount;
            lastTransferAmount = amount;
            lastTransferLimit = transferLimit;
            return transferResult;
        }
    }

    // =========================================================================
    // STEP 1: Storage & Lookup Foundation (AccountService + Account: INT-01 to INT-02)
    // =========================================================================
    @Nested
    @DisplayName("Step 1: Storage & Lookup Foundation (INT-01 to INT-02)")
    class StorageAndLookupFoundationTests {

        private AccountService accountService;

        @BeforeEach
        void setUp() {
            accountService = new AccountService();
            accountService.addAccount(new Account("ACC-1001", 1000.0, "Verified"));
            accountService.addAccount(new Account("ACC-1002", 500.0, "Verified"));
        }

        @Test
        @DisplayName("INT-01: Register and look up existing account vs. unregistered account")
        void int01_registerAndLookupExistingVsMissingAccount() {
            Account found = accountService.findAccount("ACC-1001");
            assertNotNull(found);
            assertEquals("ACC-1001", found.getAccountNumber());
            assertEquals(1000.0, found.getBalance(), 0.001);
            assertEquals("Verified", found.getStatus());

            assertNull(accountService.findAccount("ACC-9999"));
        }

        @Test
        @DisplayName("INT-02: Edge case — findAccount(null) is safe and duplicate IDs return first match")
        void int02_nullLookupIsSafeAndDuplicateIdReturnsFirstMatch() {
            // 1. Null lookup against valid account numbers returns null safely
            assertNull(accountService.findAccount(null));

            // 2. Duplicate ID keeps first registered match ahead in ArrayList
            accountService.addAccount(new Account("ACC-1001", 2500.0, "Suspended"));
            Account found = accountService.findAccount("ACC-1001");

            assertNotNull(found);
            assertEquals(1000.0, found.getBalance(), 0.001);
            assertEquals("Verified", found.getStatus());
        }
    }

    // =========================================================================
    // STEP 2: Top-Down Controller Contract with Manual Mocks (INT-03 to INT-06)
    // =========================================================================
    @Nested
    @DisplayName("Step 2: Top-Down Controller Contract with Manual Mocks (INT-03 to INT-06)")
    class TopDownControllerContractTests {

        private MockAccountService mockAccountService;
        private ClientController controller;

        @BeforeEach
        void setUp() {
            mockAccountService = new MockAccountService();
            controller = new ClientController(mockAccountService);
        }

        @Test
        @DisplayName("INT-03: Manual mock deposit maps both success and failure responses accurately")
        void int03_mockedDepositSuccessAndFailureMapping() {
            mockAccountService.depositResult = true;
            assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 250.0));
            assertEquals(1, mockAccountService.depositCallCount);
            assertEquals("ACC-1001", mockAccountService.lastDepositAccount);
            assertEquals(250.0, mockAccountService.lastDepositAmount, 0.001);

            mockAccountService.depositResult = false;
            assertEquals(
                    "Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-1001", -50.0)
            );
            assertEquals(2, mockAccountService.depositCallCount);
            assertEquals("ACC-1001", mockAccountService.lastDepositAccount);
            assertEquals(-50.0, mockAccountService.lastDepositAmount, 0.001);
        }

        @Test
        @DisplayName("INT-04: Manual mock withdrawal maps both success and failure responses accurately")
        void int04_mockedWithdrawalSuccessAndFailureMapping() {
            mockAccountService.withdrawalResult = true;
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 100.0));
            assertEquals(1, mockAccountService.withdrawalCallCount);
            assertEquals("ACC-1001", mockAccountService.lastWithdrawalAccount);
            assertEquals(100.0, mockAccountService.lastWithdrawalAmount, 0.001);

            mockAccountService.withdrawalResult = false;
            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    controller.handleWithdrawal("ACC-1001", 100.0)
            );
            assertEquals(2, mockAccountService.withdrawalCallCount);
            assertEquals("ACC-1001", mockAccountService.lastWithdrawalAccount);
            assertEquals(100.0, mockAccountService.lastWithdrawalAmount, 0.001);
        }

        @Test
        @DisplayName("INT-05: Manual mock transfer with missing target account returns 'Account not found'")
        void int05_mockedTransferWithMissingTargetAccount() {
            Account source = new Account("ACC-1001", 1000.0, "Verified");
            mockAccountService.stubAccount("ACC-1001", source);

            String response = controller.handleTransfer("ACC-1001", "ACC-9999", 100.0);

            assertEquals("Transfer failed: Account not found", response);
            assertEquals(1000.0, source.getBalance(), 0.001);
            assertEquals(2, mockAccountService.findAccountCallCount);
            assertEquals(List.of("ACC-1001", "ACC-9999"), mockAccountService.requestedAccountNumbers);
        }

        @Test
        @DisplayName("INT-06: Manual mock transfer passes exact $1000.0 limit to Account.transfer and maps results")
        void int06_mockedTransferPassesExactDailyLimit() {
            MockAccount mockSource = new MockAccount("ACC-1001", 1500.0, "Verified");
            Account target = new Account("ACC-1002", 500.0, "Verified");
            mockAccountService.stubAccount("ACC-1001", mockSource);
            mockAccountService.stubAccount("ACC-1002", target);

            mockSource.transferResult = true;
            assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 200.0));
            assertEquals(1, mockSource.transferCallCount);
            assertSame(target, mockSource.lastTransferTarget);
            assertEquals(200.0, mockSource.lastTransferAmount, 0.001);
            assertEquals(1000.0, mockSource.lastTransferLimit, 0.001);

            mockSource.transferResult = false;
            assertEquals(
                    "Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                    controller.handleTransfer("ACC-1001", "ACC-1002", 1500.0)
            );
            assertEquals(2, mockSource.transferCallCount);
            assertSame(target, mockSource.lastTransferTarget);
            assertEquals(1500.0, mockSource.lastTransferAmount, 0.001);
            assertEquals(1000.0, mockSource.lastTransferLimit, 0.001);
        }
    }

    // =========================================================================
    // STEP 3: Real End-to-End Single-Account Transactions (INT-07 to INT-13)
    // =========================================================================
    @Nested
    @DisplayName("Step 3: Real End-to-End Single-Account Transactions (INT-07 to INT-13)")
    class EndToEndSingleAccountTests {

        private AccountService accountService;
        private ClientController controller;

        @BeforeEach
        void setUp() {
            accountService = new AccountService();
            controller = new ClientController(accountService);

            accountService.addAccount(new Account("ACC-1001", 1000.0, "Verified"));
            accountService.addAccount(new Account("ACC-1002", 500.0, "Verified"));
            accountService.addAccount(new Account("ACC-2001", 1000.0, "Suspended"));
            accountService.addAccount(new Account("ACC-5002", 1000.0, "Unverified"));
        }

        @Test
        @DisplayName("INT-07: End-to-end valid deposit on Verified account updates balance")
        void int07_endToEndValidDepositOnVerifiedAccount() {
            String response = controller.handleDeposit("ACC-1001", 200.0);

            assertEquals("Deposit successful", response);
            assertEquals(1200.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-08: End-to-end zero and negative deposits fail without changing balance")
        void int08_endToEndZeroAndNegativeDepositsFail() {
            String expectedError = "Deposit failed: Invalid amount or account closed";
            assertEquals(expectedError, controller.handleDeposit("ACC-1001", 0.0));
            assertEquals(expectedError, controller.handleDeposit("ACC-1001", -50.0));
            assertEquals(1000.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-09: End-to-end deposit and withdrawal on non-existent account fail safely")
        void int09_endToEndTransactionsOnNonExistentAccountFailSafely() {
            assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-9999", 100.0));
            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    controller.handleWithdrawal("ACC-9999", 100.0)
            );
        }

        @Test
        @DisplayName("INT-10: End-to-end valid withdrawal and exact-balance withdrawal empty balance to 0.0")
        void int10_endToEndValidAndExactBalanceWithdrawals() {
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 50.0));
            assertEquals(950.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);

            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 950.0));
            assertEquals(0.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-11: End-to-end overdraft (1000.01), zero, and negative withdrawals fail")
        void int11_endToEndOverdraftZeroAndNegativeWithdrawalsFail() {
            String expectedError =
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";

            assertEquals(expectedError, controller.handleWithdrawal("ACC-1001", 1000.01));
            assertEquals(expectedError, controller.handleWithdrawal("ACC-1001", 0.0));
            assertEquals(expectedError, controller.handleWithdrawal("ACC-1001", -50.0));
            assertEquals(1000.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-12: End-to-end Suspended account blocks both withdrawal and transfer")
        void int12_endToEndSuspendedAccountBlocksWithdrawalAndTransfer() {
            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    controller.handleWithdrawal("ACC-2001", 50.0)
            );
            assertEquals(
                    "Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                    controller.handleTransfer("ACC-2001", "ACC-1002", 50.0)
            );

            assertEquals(1000.0, accountService.findAccount("ACC-2001").getBalance(), 0.001);
            assertEquals(500.0, accountService.findAccount("ACC-1002").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-13: Unverified account rejects deposit, withdrawal, and transfers until verified")
        void int13_unverifiedAccountBlocksTransactionsUntilVerified() {
            // While Unverified, deposit, withdrawal, outgoing transfer, and incoming transfer must all fail
            assertEquals("Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-5002", 100.0));
            assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    controller.handleWithdrawal("ACC-5002", 100.0));
            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                    controller.handleTransfer("ACC-5002", "ACC-1002", 100.0));
            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                    controller.handleTransfer("ACC-1001", "ACC-5002", 100.0));
            assertEquals(1000.0, accountService.findAccount("ACC-5002").getBalance(), 0.001);
            assertEquals(1000.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
            assertEquals(500.0, accountService.findAccount("ACC-1002").getBalance(), 0.001);

            // Once verified by admin, deposits and withdrawals succeed
            accountService.findAccount("ACC-5002").updateStatus("Verify");
            assertEquals("Verified", accountService.findAccount("ACC-5002").getStatus());
            assertEquals("Deposit successful", controller.handleDeposit("ACC-5002", 200.0));
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5002", 100.0));
            assertEquals(1100.0, accountService.findAccount("ACC-5002").getBalance(), 0.001);
        }
    }

    // =========================================================================
    // STEP 4: Real End-to-End Multi-Account Transfers, Closed State & Lifecycle
    // (INT-14 to INT-18, INT-21 to INT-23)
    // =========================================================================
    @Nested
    @DisplayName("Step 4: Real End-to-End Multi-Account Transfers, Closed State & Lifecycle (INT-14 to INT-18, INT-21 to INT-23)")
    class EndToEndTransfersAndLifecycleTests {

        private AccountService accountService;
        private ClientController controller;

        @BeforeEach
        void setUp() {
            accountService = new AccountService();
            controller = new ClientController(accountService);

            accountService.addAccount(new Account("ACC-1001", 1000.0, "Verified"));
            accountService.addAccount(new Account("ACC-1002", 500.0, "Verified"));
            accountService.addAccount(new Account("ACC-2001", 1000.0, "Suspended"));
            accountService.addAccount(new Account("ACC-3001", 1000.0, "Closed"));
            accountService.addAccount(new Account("ACC-4001", 1500.0, "Verified"));
        }

        @Test
        @DisplayName("INT-14: End-to-end Closed account blocks deposit, withdrawal, and incoming transfer")
        void int14_endToEndClosedAccountBlocksDepositWithdrawalAndIncomingTransfer() {
            String depositResponse = controller.handleDeposit("ACC-3001", 100.0);
            String withdrawResponse = controller.handleWithdrawal("ACC-3001", 50.0);
            String incomingTransferResponse = controller.handleTransfer("ACC-1001", "ACC-3001", 300.0);

            assertEquals("Deposit failed: Invalid amount or account closed", depositResponse);
            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    withdrawResponse
            );
            assertEquals(
                    "Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                    incomingTransferResponse
            );
            assertEquals(1000.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
            assertEquals(1000.0, accountService.findAccount("ACC-3001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-15: End-to-end valid transfer between two Verified accounts updates both balances")
        void int15_endToEndValidTransferBetweenVerifiedAccounts() {
            String response = controller.handleTransfer("ACC-1001", "ACC-1002", 300.0);

            assertEquals("Transfer successful", response);
            assertEquals(700.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
            assertEquals(800.0, accountService.findAccount("ACC-1002").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-16: End-to-end transfer enforces strict $1000.00 daily transfer limit boundary")
        void int16_endToEndTransferLimitBoundaryAt1000() {
            String expectedFailure = "Transfer failed: Check status, balance, or transfer limit ($1000.0)";

            // $1000.01 exceeds the $1000.0 limit even though ACC-4001 has $1500.0 balance
            String overLimitResponse = controller.handleTransfer("ACC-4001", "ACC-1002", 1000.01);
            assertEquals(expectedFailure, overLimitResponse);
            assertEquals(1500.0, accountService.findAccount("ACC-4001").getBalance(), 0.001);
            assertEquals(500.0, accountService.findAccount("ACC-1002").getBalance(), 0.001);

            // Exactly $1000.00 is at the allowed boundary and must succeed
            String exactLimitResponse = controller.handleTransfer("ACC-4001", "ACC-1002", 1000.00);
            assertEquals("Transfer successful", exactLimitResponse);
            assertEquals(500.0, accountService.findAccount("ACC-4001").getBalance(), 0.001);
            assertEquals(1500.0, accountService.findAccount("ACC-1002").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-17: Self-transfer is rejected and leaves balance unchanged")
        void int17_selfTransferIsRejectedAndLeavesBalanceUnchanged() {
            String response = controller.handleTransfer("ACC-1001", "ACC-1001", 100.0);

            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)", response);
            assertEquals(1000.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-18: Full account lifecycle integration (Unverified -> Verified -> Suspended -> Appeal -> Closed)")
        void int18_endToEndFullAccountLifecycleIntegration() {
            Account lifecycleAccount = new Account("ACC-5001", 1000.0, "Unverified");
            accountService.addAccount(lifecycleAccount);

            // 1. Verify -> Verified (withdraw succeeds)
            lifecycleAccount.updateStatus("Verify");
            assertEquals("Verified", accountService.findAccount("ACC-5001").getStatus());
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));
            assertEquals(900.0, accountService.findAccount("ACC-5001").getBalance(), 0.001);

            // 2. Violation -> Suspended (withdraw blocked)
            lifecycleAccount.updateStatus("Violation");
            assertEquals("Suspended", accountService.findAccount("ACC-5001").getStatus());
            assertNotEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));
            assertEquals(900.0, accountService.findAccount("ACC-5001").getBalance(), 0.001);

            // 3. Appeal -> Verified again (withdraw unlocked)
            lifecycleAccount.updateStatus("Appeal");
            assertEquals("Verified", accountService.findAccount("ACC-5001").getStatus());
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));
            assertEquals(800.0, accountService.findAccount("ACC-5001").getBalance(), 0.001);

            // 4. AdminAction -> Closed (deposit & withdraw blocked; illegal Appeal ignored)
            lifecycleAccount.updateStatus("AdminAction");
            assertEquals("Closed", accountService.findAccount("ACC-5001").getStatus());
            assertEquals("Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-5001", 100.0));
            assertNotEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));

            lifecycleAccount.updateStatus("Appeal");
            assertEquals("Closed", accountService.findAccount("ACC-5001").getStatus());
            assertEquals(800.0, accountService.findAccount("ACC-5001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-21: End-to-end deposit to Suspended account fails and leaves balance unchanged")
        void int21_endToEndDepositToSuspendedAccountFails() {
            String response = controller.handleDeposit("ACC-2001", 100.0);

            assertEquals("Deposit failed: Invalid amount or account closed", response);
            assertEquals(1000.0, accountService.findAccount("ACC-2001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-22: End-to-end transfer to Suspended target fails with both balances unchanged")
        void int22_endToEndTransferToSuspendedTargetFailsWithNoMoneyLost() {
            String response = controller.handleTransfer("ACC-1001", "ACC-2001", 200.0);

            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)", response);
            assertEquals(1000.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
            assertEquals(1000.0, accountService.findAccount("ACC-2001").getBalance(), 0.001);
        }

        @Test
        @DisplayName("INT-23: Non-finite amounts (NaN, Infinity) must be rejected without corrupting balances")
        void int23_nonFiniteAmountsMustBeRejectedWithoutCorruptingBalances() {
            assertEquals("Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-1001", Double.NaN));
            assertEquals("Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-1001", Double.POSITIVE_INFINITY));
            assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    controller.handleWithdrawal("ACC-1001", Double.NaN));
            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                    controller.handleTransfer("ACC-1001", "ACC-1002", Double.NaN));

            assertEquals(1000.0, accountService.findAccount("ACC-1001").getBalance(), 0.001);
            assertEquals(500.0, accountService.findAccount("ACC-1002").getBalance(), 0.001);
        }
    }
}
