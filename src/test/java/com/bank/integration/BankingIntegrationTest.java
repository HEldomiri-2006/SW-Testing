package com.bank.integration;

import com.bank.Account;
import com.bank.AccountRepository;
import com.bank.AccountService;
import com.bank.ClientController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Banking System Integration Tests (GUI -> ClientController -> AccountService -> Account)")
class BankingIntegrationTest {

    // =========================================================================
    // GROUP A: Mocked Integration Tests using Mockito (IT01 - IT06)
    // Verifies how layers communicate without needing a real database.
    // =========================================================================
    @Nested
    @ExtendWith(MockitoExtension.class)
    @DisplayName("Group A: Mocked Collaboration Tests (Mockito)")
    class MockedIntegrationTests {

        @Mock
        private AccountService mockAccountService;

        @InjectMocks
        private ClientController controller;

        @Mock
        private AccountRepository mockRepository;

        @Test
        @DisplayName("IT01: Valid deposit input delegates to AccountService and returns success message")
        void it01_validDepositInputDelegatesToServiceAndReturnsSuccessMessage() {
            when(mockAccountService.processDeposit("ACC-1001", 250.0)).thenReturn(true);

            String response = controller.handleDepositInput("ACC-1001", "250.00");

            assertEquals("Deposit successful", response);
            verify(mockAccountService, times(1)).processDeposit("ACC-1001", 250.0);
        }

        @Test
        @DisplayName("IT02: Non-numeric deposit input is rejected before calling AccountService")
        void it02_nonNumericDepositInputRejectedBeforeCallingService() {
            String response = controller.handleDepositInput("ACC-1001", "abc");

            assertEquals("Error: Invalid numeric amount", response);
            verifyNoInteractions(mockAccountService);
        }

        @Test
        @DisplayName("IT03: Blank withdrawal input is rejected before calling AccountService")
        void it03_blankWithdrawalInputRejectedBeforeCallingService() {
            String response = controller.handleWithdrawalInput("ACC-1001", "   ");

            assertEquals("Error: Amount is required", response);
            verifyNoInteractions(mockAccountService);
        }

        @Test
        @DisplayName("IT04: Negative withdrawal input is blocked at controller before reaching AccountService")
        void it04_negativeWithdrawalInputRejectedBeforeCallingService() {
            String response = controller.handleWithdrawalInput("ACC-1001", "-50");

            assertEquals("Error: Amount must be greater than zero", response);
            verifyNoInteractions(mockAccountService);
        }

        @Test
        @DisplayName("IT05: Mocked AccountService withdrawal failure returns GUI failure message")
        void it05_mockedServiceWithdrawalFailureReturnsErrorMessage() {
            when(mockAccountService.processWithdrawal("ACC-1001", 100.0)).thenReturn(false);

            String response = controller.handleWithdrawal("ACC-1001", 100.0);

            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    response
            );
            verify(mockAccountService, times(1)).processWithdrawal("ACC-1001", 100.0);
        }

        @Test
        @DisplayName("IT06: AccountService saves to repository on valid deposit and never saves on failure")
        void it06_repositorySaveCalledOnSuccessAndNeverOnFailure() {
            AccountService serviceWithMockRepo = new AccountService(mockRepository);
            Account verifiedAccount = new Account("ACC-1001", 1000.0, "Verified");
            Account closedAccount = new Account("ACC-9999", 500.0, "Closed");

            when(mockRepository.findByAccountNumber("ACC-1001")).thenReturn(verifiedAccount);
            when(mockRepository.findByAccountNumber("ACC-9999")).thenReturn(closedAccount);

            // Valid deposit should update balance AND persist to repository
            boolean validResult = serviceWithMockRepo.processDeposit("ACC-1001", 200.0);
            assertTrue(validResult);
            assertEquals(1200.0, verifiedAccount.getBalance(), 0.001);
            verify(mockRepository, times(1)).save("ACC-1001", verifiedAccount);

            // Failed deposit on Closed account should NOT write to repository
            boolean failedResult = serviceWithMockRepo.processDeposit("ACC-9999", 200.0);
            assertFalse(failedResult);
            assertEquals(500.0, closedAccount.getBalance(), 0.001);
            verify(mockRepository, never()).save("ACC-9999", closedAccount);
        }
    }

    // =========================================================================
    // GROUP B: Real End-to-End Integration Tests (IT07 - IT15)
    // Uses real ClientController -> real AccountService -> real Account objects.
    // =========================================================================
    @Nested
    @DisplayName("Group B: End-to-End Integration Tests (Real Objects)")
    class EndToEndIntegrationTests {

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
        @DisplayName("IT07: End-to-end valid deposit updates balance and returns 'Deposit successful'")
        void it07_endToEndValidDepositUpdatesBalanceAndReturnsSuccess() {
            String response = controller.handleDepositInput("ACC-1001", "200.00");

            assertEquals("Deposit successful", response);
            assertEquals(1200.0, controller.getAccountBalance("ACC-1001"), 0.001);
        }

        @Test
        @DisplayName("IT08: End-to-end valid withdrawal updates balance and returns 'Withdrawal successful'")
        void it08_endToEndValidWithdrawalUpdatesBalanceAndReturnsSuccess() {
            String response = controller.handleWithdrawalInput("ACC-1001", "50");

            assertEquals("Withdrawal successful", response);
            assertEquals(950.0, controller.getAccountBalance("ACC-1001"), 0.001);
        }

        @Test
        @DisplayName("IT09: End-to-end overdraft withdrawal is blocked and leaves balance unchanged")
        void it09_endToEndOverdraftWithdrawalBlockedAndBalanceUnchanged() {
            String response = controller.handleWithdrawal("ACC-1001", 1500.0);

            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    response
            );
            assertEquals(1000.0, controller.getAccountBalance("ACC-1001"), 0.001);
        }

        @Test
        @DisplayName("IT10: End-to-end withdrawal from Suspended account is blocked")
        void it10_endToEndSuspendedAccountBlocksWithdrawal() {
            String response = controller.handleWithdrawal("ACC-2001", 50.0);

            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    response
            );
            assertEquals(1000.0, controller.getAccountBalance("ACC-2001"), 0.001);
        }

        @Test
        @DisplayName("IT11: End-to-end deposit and withdrawal on Closed account are both blocked")
        void it11_endToEndClosedAccountBlocksDepositAndWithdrawal() {
            String depositResponse = controller.handleDeposit("ACC-3001", 100.0);
            String withdrawResponse = controller.handleWithdrawal("ACC-3001", 50.0);

            assertEquals("Deposit failed: Invalid amount or account closed", depositResponse);
            assertEquals(
                    "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    withdrawResponse
            );
            assertEquals(1000.0, controller.getAccountBalance("ACC-3001"), 0.001);
        }

        @Test
        @DisplayName("IT12: End-to-end valid transfer updates both source and recipient balances")
        void it12_endToEndValidTransferUpdatesBothAccounts() {
            String response = controller.handleTransferInput("ACC-1001", "ACC-1002", "300");

            assertEquals("Transfer successful", response);
            assertEquals(700.0, controller.getAccountBalance("ACC-1001"), 0.001);
            assertEquals(800.0, controller.getAccountBalance("ACC-1002"), 0.001);
        }

        @Test
        @DisplayName("IT13: End-to-end transfer to Closed account fails without deducting source funds")
        void it13_endToEndTransferToClosedAccountBlockedWithNoMoneyLost() {
            String response = controller.handleTransfer("ACC-1001", "ACC-3001", 300.0);

            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)", response);
            assertEquals(1000.0, controller.getAccountBalance("ACC-1001"), 0.001);
            assertEquals(1000.0, controller.getAccountBalance("ACC-3001"), 0.001);
        }

        @Test
        @DisplayName("IT14: End-to-end transfer enforces strict $1000.00 daily transfer limit boundary")
        void it14_endToEndTransferLimitBoundaryEnforcedAt1000() {
            // $1000.01 exceeds the $1000.0 limit even though ACC-4001 has $1500.0 balance
            String overLimitResponse = controller.handleTransfer("ACC-4001", "ACC-1002", 1000.01);
            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)", overLimitResponse);
            assertEquals(1500.0, controller.getAccountBalance("ACC-4001"), 0.001);
            assertEquals(500.0, controller.getAccountBalance("ACC-1002"), 0.001);

            // Exactly $1000.00 is at the allowed boundary and must succeed
            String exactLimitResponse = controller.handleTransfer("ACC-4001", "ACC-1002", 1000.00);
            assertEquals("Transfer successful", exactLimitResponse);
            assertEquals(500.0, controller.getAccountBalance("ACC-4001"), 0.001);
            assertEquals(1500.0, controller.getAccountBalance("ACC-1002"), 0.001);
        }

        @Test
        @DisplayName("IT15: Full account lifecycle integration (Unverified -> Verified -> Suspended -> Appeal -> Closed)")
        void it15_endToEndFullAccountLifecycleIntegration() {
            Account lifecycleAccount = new Account("ACC-5001", 1000.0, "Unverified");
            accountService.addAccount(lifecycleAccount);

            // 1. Admin verifies account -> Verified
            lifecycleAccount.updateStatus("Verify");
            assertEquals("Verified", controller.getAccountStatus("ACC-5001"));
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));
            assertEquals(900.0, controller.getAccountBalance("ACC-5001"), 0.001);

            // 2. Violation -> Suspended (withdrawals blocked)
            lifecycleAccount.updateStatus("Violation");
            assertEquals("Suspended", controller.getAccountStatus("ACC-5001"));
            assertNotEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));
            assertEquals(900.0, controller.getAccountBalance("ACC-5001"), 0.001);

            // 3. Appeal -> Verified again (withdrawals unlocked)
            lifecycleAccount.updateStatus("Appeal");
            assertEquals("Verified", controller.getAccountStatus("ACC-5001"));
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));
            assertEquals(800.0, controller.getAccountBalance("ACC-5001"), 0.001);

            // 4. AdminAction -> Closed (all transactions blocked; illegal Appeal ignored)
            lifecycleAccount.updateStatus("AdminAction");
            assertEquals("Closed", controller.getAccountStatus("ACC-5001"));
            assertEquals("Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-5001", 100.0));
            assertNotEquals("Withdrawal successful", controller.handleWithdrawal("ACC-5001", 100.0));
            lifecycleAccount.updateStatus("Appeal");
            assertEquals("Closed", controller.getAccountStatus("ACC-5001"));
            assertEquals(800.0, controller.getAccountBalance("ACC-5001"), 0.001);
        }
    }
}
