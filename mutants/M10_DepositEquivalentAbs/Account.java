package com.bank;

public class Account {

    private String accountNumber;
    private double balance;
    private final int creditScore;
    private String status; // "Unverified", "Verified", "Suspended", "Closed"

    public Account(String accountNumber, double initialBalance, String initialStatus) {
        // Preserve existing behavior for accounts created without an explicit score.
        this(accountNumber, initialBalance, initialStatus, 600);
    }

    public Account(String accountNumber, double initialBalance, String initialStatus, int creditScore) {
        this.creditScore = creditScore;
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    // Keep the original constructor for tests that do not use account lookup.
    public Account(double initialBalance, String initialStatus) {
        this("ACC-0000", initialBalance, initialStatus);
    }

    public boolean deposit(double amount) {
        if (status.equals("Closed") || amount <= 0) {
            return false;
        }
        // M10: Equivalent ABS mutation (balance += amount -> balance += Math.abs(amount))
        balance += Math.abs(amount);
        return true;
    }

    public boolean withdraw(double amount) {
        if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) {
            return false;
        }
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }

    public boolean transfer(Account targetAccount, double amount, double transferLimit) {
        if (status.equals("Closed") || status.equals("Suspended")) {
            return false;
        }
        if (amount <= 0 || amount > transferLimit || amount > balance) {
            return false;
        }
        if (targetAccount == null || targetAccount.getStatus().equals("Closed")) {
            return false;
        }

        this.balance -= amount;
        targetAccount.deposit(amount);
        return true;
    }

    public void updateStatus(String trigger) {
        switch (trigger) {
            case "Verify":
                if (this.status.equals("Unverified")) this.status = "Verified";
                break;
            case "Violation":
                if (this.status.equals("Verified")) this.status = "Suspended";
                break;
            case "AdminAction":
                this.status = "Closed";
                break;
            case "Appeal":
                if (this.status.equals("Suspended")) this.status = "Verified";
                break;
            default:
                // No change for invalid triggers
                break;
        }
    }

    public int getCreditScore() {
        return creditScore;
    }

    public double getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
