package com.bank;

public class ClientController {

    private AccountService accountService;
    private double dailyTransferLimit = 1000.0; // Defined limit rule

    public ClientController(AccountService accountService) {
        this.accountService = accountService;
    }

    public String handleDeposit(String accountNumber, double amount) {
        boolean success = accountService.processDeposit(accountNumber, amount);
        if (success) {
            return "Deposit successful";
        } else {
            return "Deposit failed: Invalid amount or account closed";
        }
    }

    public String handleWithdrawal(String accountNumber, double amount) {
        Account account = accountService.findAccount(accountNumber);
        if (account == null) {
            return "Withdrawal failed: Account not found";
        }

        String failure = "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
        String rejection = creditRejection(account, amount, failure);
        if (!rejection.isEmpty()) {
            return rejection;
        }
        return account.withdraw(amount) ? "Withdrawal successful" : failure;
    }

    public String handleTransfer(String sourceAccNo, String targetAccNo, double amount) {
        Account source = accountService.findAccount(sourceAccNo);
        Account target = accountService.findAccount(targetAccNo);
        if (source == null || target == null) {
            return "Transfer failed: Account not found";
        }

        String failure = "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
        String rejection = creditRejection(source, amount, failure);
        if (!rejection.isEmpty()) {
            return rejection;
        }
        return source.transfer(target, amount, dailyTransferLimit) ? "Transfer successful" : failure;
    }

    private String creditRejection(Account account, double amount, String statusFailure) {
        CreditScoreService service = new CreditScoreService();
        if (service.checkCreditScore(account.getCreditScore(), amount, account.getStatus())) {
            return "";
        }
        return service.getFailureMsg().isEmpty() ? statusFailure : service.getFailureMsg();
    }
}
