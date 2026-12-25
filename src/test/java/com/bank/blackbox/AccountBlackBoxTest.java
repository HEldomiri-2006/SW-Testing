package com.bank.blackbox;

import com.bank.Account;
import com.bank.AccountService;
import com.bank.ClientController;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountBlackBoxTest {
    private static final double LIMIT = 1000.00;

    // Equivalence partitioning (EP): typical amounts and account statuses
    @ParameterizedTest
    @CsvSource({
            "Verified, 25.00, true",
            "Suspended, 25.00, true",
            "Unverified, 25.00, false",
            "Closed, 25.00, false",
            "Verified, -50.00, false"
    })
    void epDepositResult(String status, double amount, boolean accepted) {
        Account account = new Account(100, status);
        assertEquals(accepted, account.deposit(amount));
    }

    @ParameterizedTest
    @CsvSource({
            "Verified, 25.00, 125.00",
            "Suspended, 25.00, 125.00",
            "Unverified, 25.00, 100.00",
            "Closed, 25.00, 100.00",
            "Verified, -50.00, 100.00"
    })
    void epBalanceAfterDeposit(String status, double amount, double expectedBalance) {
        Account account = new Account(100, status);
        account.deposit(amount);
        assertEquals(expectedBalance, account.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({
            "Verified, 25.00, true",
            "Suspended, 25.00, false",
            "Unverified, 25.00, false",
            "Closed, 25.00, false",
            "Verified, -50.00, false",
            "Verified, 150.00, false"
    })
    void epWithdrawalResult(String status, double amount, boolean accepted) {
        Account account = new Account(100, status);
        assertEquals(accepted, account.withdraw(amount));
    }

    @ParameterizedTest
    @CsvSource({
            "Verified, 25.00, 75.00",
            "Suspended, 25.00, 100.00",
            "Unverified, 25.00, 100.00",
            "Closed, 25.00, 100.00",
            "Verified, -50.00, 100.00",
            "Verified, 150.00, 100.00"
    })
    void epBalanceAfterWithdrawal(String status, double amount, double expectedBalance) {
        Account account = new Account(100, status);
        account.withdraw(amount);
        assertEquals(expectedBalance, account.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({
            "Verified, Verified, 100.00, 25.00, true",
            "Suspended, Verified, 100.00, 25.00, false",
            "Closed, Verified, 100.00, 25.00, false",
            "Verified, Closed, 100.00, 25.00, false",
            "Verified, Verified, 100.00, -50.00, false",
            "Verified, Verified, 100.00, 150.00, false",
            "Verified, Verified, 2000.00, 1500.00, false"
    })
    void epTransferResult(String sourceStatus, String targetStatus,
            double balance, double amount, boolean accepted) {
        Account source = new Account("ACC-1001", balance, sourceStatus);
        Account target = new Account("ACC-1002", 50, targetStatus);
        assertEquals(accepted, source.transfer(target, amount, LIMIT));
    }

    @ParameterizedTest
    @CsvSource({
            "Verified, Verified, 100.00, 25.00, 75.00",
            "Suspended, Verified, 100.00, 25.00, 100.00",
            "Closed, Verified, 100.00, 25.00, 100.00",
            "Verified, Closed, 100.00, 25.00, 100.00",
            "Verified, Verified, 100.00, -50.00, 100.00",
            "Verified, Verified, 100.00, 150.00, 100.00",
            "Verified, Verified, 2000.00, 1500.00, 2000.00"
    })
    void epSourceBalanceAfterTransfer(String sourceStatus, String targetStatus,
            double balance, double amount, double expectedBalance) {
        Account source = new Account("ACC-1001", balance, sourceStatus);
        Account target = new Account("ACC-1002", 50, targetStatus);
        source.transfer(target, amount, LIMIT);
        assertEquals(expectedBalance, source.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({
            "Verified, Verified, 100.00, 25.00, 75.00",
            "Suspended, Verified, 100.00, 25.00, 50.00",
            "Closed, Verified, 100.00, 25.00, 50.00",
            "Verified, Closed, 100.00, 25.00, 50.00",
            "Verified, Verified, 100.00, -50.00, 50.00",
            "Verified, Verified, 100.00, 150.00, 50.00",
            "Verified, Verified, 2000.00, 1500.00, 50.00"
    })
    void epTargetBalanceAfterTransfer(String sourceStatus, String targetStatus,
            double balance, double amount, double expectedBalance) {
        Account source = new Account("ACC-1001", balance, sourceStatus);
        Account target = new Account("ACC-1002", 50, targetStatus);
        source.transfer(target, amount, LIMIT);
        assertEquals(expectedBalance, target.getBalance(), 0.000001);
    }

    // Boundary value analysis (BVA): zero, available balance and transfer limit
    @ParameterizedTest
    @CsvSource({
            "-0.01, false",
            "0.00, false",
            "0.01, true"
    })
    void bvaDepositResult(double amount, boolean accepted) {
        Account account = new Account(100, "Verified");
        assertEquals(accepted, account.deposit(amount));
    }

    @ParameterizedTest
    @CsvSource({
            "-0.01, 100.00",
            "0.00, 100.00",
            "0.01, 100.01"
    })
    void bvaBalanceAfterDeposit(double amount, double expectedBalance) {
        Account account = new Account(100, "Verified");
        account.deposit(amount);
        assertEquals(expectedBalance, account.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({
            "-0.01, false",
            "0.00, false",
            "0.01, true",
            "99.99, true",
            "100.00, true",
            "100.01, false"
    })
    void bvaWithdrawalResult(double amount, boolean accepted) {
        Account account = new Account(100, "Verified");
        assertEquals(accepted, account.withdraw(amount));
    }

    @ParameterizedTest
    @CsvSource({
            "-0.01, 100.00",
            "0.00, 100.00",
            "0.01, 99.99",
            "99.99, 0.01",
            "100.00, 0.00",
            "100.01, 100.00"
    })
    void bvaBalanceAfterWithdrawal(double amount, double expectedBalance) {
        Account account = new Account(100, "Verified");
        account.withdraw(amount);
        assertEquals(expectedBalance, account.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({
            "100.00, -0.01, false",
            "100.00, 0.00, false",
            "100.00, 0.01, true",
            "100.00, 99.99, true",
            "100.00, 100.00, true",
            "100.00, 100.01, false",
            "2000.00, 999.99, true",
            "2000.00, 1000.00, true",
            "2000.00, 1000.01, false"
    })
    void bvaTransferResult(double balance, double amount, boolean accepted) {
        Account source = new Account("ACC-1001", balance, "Verified");
        Account target = new Account("ACC-1002", 50, "Verified");
        assertEquals(accepted, source.transfer(target, amount, LIMIT));
    }

    @ParameterizedTest
    @CsvSource({
            "100.00, -0.01, 100.00",
            "100.00, 0.00, 100.00",
            "100.00, 0.01, 99.99",
            "100.00, 99.99, 0.01",
            "100.00, 100.00, 0.00",
            "100.00, 100.01, 100.00",
            "2000.00, 999.99, 1000.01",
            "2000.00, 1000.00, 1000.00",
            "2000.00, 1000.01, 2000.00"
    })
    void bvaSourceBalanceAfterTransfer(double balance, double amount, double expectedBalance) {
        Account source = new Account("ACC-1001", balance, "Verified");
        Account target = new Account("ACC-1002", 50, "Verified");
        source.transfer(target, amount, LIMIT);
        assertEquals(expectedBalance, source.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({
            "100.00, -0.01, 50.00",
            "100.00, 0.00, 50.00",
            "100.00, 0.01, 50.01",
            "100.00, 99.99, 149.99",
            "100.00, 100.00, 150.00",
            "100.00, 100.01, 50.00",
            "2000.00, 999.99, 1049.99",
            "2000.00, 1000.00, 1050.00",
            "2000.00, 1000.01, 50.00"
    })
    void bvaTargetBalanceAfterTransfer(double balance, double amount, double expectedBalance) {
        Account source = new Account("ACC-1001", balance, "Verified");
        Account target = new Account("ACC-1002", 50, "Verified");
        source.transfer(target, amount, LIMIT);
        assertEquals(expectedBalance, target.getBalance(), 0.000001);
    }

    // Daily limit BVA: each transfer is individually within the limit.
    private final Account sender = new Account("ACC-1001", 2000, "Verified");
    private final Account receiver = new Account("ACC-1002", 50, "Verified");

    private String transferTwice(double secondAmount) {
        AccountService service = new AccountService();
        service.addAccount(sender);
        service.addAccount(receiver);
        ClientController controller = new ClientController(service);
        controller.handleTransfer("ACC-1001", "ACC-1002", 600);
        return controller.handleTransfer("ACC-1001", "ACC-1002", secondAmount);
    }

    @ParameterizedTest
    @CsvSource({
            "399.99, Transfer successful",
            "400.00, Transfer successful",
            "400.01, 'Transfer failed: Check status, balance, or transfer limit ($1,000.00)'"
    })
    void bvaDailyTransferResult(double secondAmount, String expectedMessage) {
        assertEquals(expectedMessage, transferTwice(secondAmount));
    }

    @ParameterizedTest
    @CsvSource({"399.99, 1000.01", "400.00, 1000.00", "400.01, 1400.00"})
    void bvaDailySenderBalance(double secondAmount, double expectedBalance) {
        transferTwice(secondAmount);
        assertEquals(expectedBalance, sender.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({"399.99, 1049.99", "400.00, 1050.00", "400.01, 650.00"})
    void bvaDailyReceiverBalance(double secondAmount, double expectedBalance) {
        transferTwice(secondAmount);
        assertEquals(expectedBalance, receiver.getBalance(), 0.000001);
    }
}
