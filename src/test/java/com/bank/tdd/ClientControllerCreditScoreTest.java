package com.bank.tdd;

import com.bank.Account;
import com.bank.AccountService;
import com.bank.ClientController;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientControllerCreditScoreTest {
    private static final String DENIED =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private final AccountService accounts = new AccountService();
    private final ClientController controller = new ClientController(accounts);

    @ParameterizedTest
    @CsvSource({
            "599, 500.00, Withdrawal successful, 500.00",
            "599, 500.01, " + DENIED + ", 1000.00",
            "600, 500.01, Withdrawal successful, 499.99"
    })
    void checksWithdrawal(int score, double amount, String message, double balance) {
        Account account = new Account("ACC-1001", 1000, "Verified", score);
        accounts.addAccount(account);

        assertEquals(message, controller.handleWithdrawal("ACC-1001", amount));
        assertEquals(balance, account.getBalance(), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({
            "599, 500.00, Transfer successful, 500.00, 550.00",
            "599, 500.01, " + DENIED + ", 1000.00, 50.00",
            "600, 500.01, Transfer successful, 499.99, 550.01"
    })
    void checksSenderScore(int score, double amount, String message, double sentBalance, double receivedBalance) {
        Account sender = new Account("ACC-1001", 1000, "Verified", score);
        Account receiver = new Account("ACC-1002", 50, "Verified", 300);
        accounts.addAccount(sender);
        accounts.addAccount(receiver);

        assertEquals(message, controller.handleTransfer("ACC-1001", "ACC-1002", amount));
        assertEquals(sentBalance, sender.getBalance(), 0.000001);
        assertEquals(receivedBalance, receiver.getBalance(), 0.000001);
    }
}
