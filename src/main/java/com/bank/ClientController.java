package com.bank;

public class ClientController {

    private final AccountService accountService;
    private final double dailyTransferLimit = 1000.0; // Official daily/per-transaction limit rule

    public ClientController(AccountService accountService) {
        if (accountService == null) {
            throw new IllegalArgumentException("AccountService must not be null");
        }
        this.accountService = accountService;
    }

    // Official method matching BankingSystemCodePackage.java
    public String handleDeposit(String accountNumber, double amount) {
        boolean success = accountService.processDeposit(accountNumber, amount);
        if (success) {
            return "Deposit successful";
        }
        return "Deposit failed: Invalid amount or account closed";
    }

    // GUI-facing overload accepting raw String text from an HTML input field
    public String handleDepositInput(String accountNumber, String rawAmount) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return "Error: Account number is required";
        }
        String validationError = validateRawAmount(rawAmount);
        if (validationError != null) {
            return validationError;
        }
        double amount = Double.parseDouble(rawAmount.trim());
        return handleDeposit(accountNumber.trim(), amount);
    }

    // Official method matching BankingSystemCodePackage.java
    public String handleWithdrawal(String accountNumber, double amount) {
        boolean success = accountService.processWithdrawal(accountNumber, amount);
        if (success) {
            return "Withdrawal successful";
        }
        return "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
    }

    // GUI-facing overload accepting raw String text from an HTML input field
    public String handleWithdrawalInput(String accountNumber, String rawAmount) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return "Error: Account number is required";
        }
        String validationError = validateRawAmount(rawAmount);
        if (validationError != null) {
            return validationError;
        }
        double amount = Double.parseDouble(rawAmount.trim());
        return handleWithdrawal(accountNumber.trim(), amount);
    }

    // Official method matching BankingSystemCodePackage.java and Guidelines Section 4
    public String handleTransfer(String sourceAccNo, String targetAccNo, double amount) {
        Account source = accountService.findAccount(sourceAccNo);
        Account target = accountService.findAccount(targetAccNo);

        if (source == null || target == null) {
            return "Transfer failed: Account not found";
        }

        boolean success = accountService.processTransfer(sourceAccNo, targetAccNo, amount, dailyTransferLimit);
        if (success) {
            return "Transfer successful";
        }
        return "Transfer failed: Check status, balance, or transfer limit ($" + dailyTransferLimit + ")";
    }

    // GUI-facing overload accepting raw String text from an HTML input field
    public String handleTransferInput(String sourceAccNo, String targetAccNo, String rawAmount) {
        if (sourceAccNo == null || sourceAccNo.trim().isEmpty()) {
            return "Error: Source account is required";
        }
        if (targetAccNo == null || targetAccNo.trim().isEmpty()) {
            return "Error: Recipient account is required";
        }
        if (sourceAccNo.trim().equals(targetAccNo.trim())) {
            return "Error: Cannot transfer to the same account";
        }
        String validationError = validateRawAmount(rawAmount);
        if (validationError != null) {
            return validationError;
        }
        double amount = Double.parseDouble(rawAmount.trim());
        return handleTransfer(sourceAccNo.trim(), targetAccNo.trim(), amount);
    }

    public String getAccountStatus(String accountNumber) {
        Account account = accountService.findAccount(accountNumber);
        if (account == null) {
            return "Unknown";
        }
        return account.getStatus();
    }

    public double getAccountBalance(String accountNumber) {
        Account account = accountService.findAccount(accountNumber);
        if (account == null) {
            return -1.0;
        }
        return account.getBalance();
    }

    public double getDailyTransferLimit() {
        return dailyTransferLimit;
    }

    private String validateRawAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.trim().isEmpty()) {
            return "Error: Amount is required";
        }
        double parsedAmount;
        try {
            parsedAmount = Double.parseDouble(rawAmount.trim());
        } catch (NumberFormatException e) {
            return "Error: Invalid numeric amount";
        }
        if (Double.isNaN(parsedAmount) || Double.isInfinite(parsedAmount) || parsedAmount <= 0) {
            return "Error: Amount must be greater than zero";
        }
        return null;
    }
}
