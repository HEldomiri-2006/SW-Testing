package com.bank;

public class CreditScoreService {
    private static final int MIN_CREDIT_SCORE = 300;
    private static final int MAX_CREDIT_SCORE = 850;
    private static final String INVALID_SCORE_MSG =
            "Invalid credit score. Score must be between 300 and 850.";
    private static final String DENIED_MSG =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private String failureMsg = "";

    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        failureMsg = "";
        if ("Closed".equals(accountStatus) || "Suspended".equals(accountStatus)) {
            return false;
        }
        if (creditScore < MIN_CREDIT_SCORE || creditScore > MAX_CREDIT_SCORE) {
            throw new IllegalArgumentException(INVALID_SCORE_MSG);
        }
        if (amount <= 500.00) {
            return true;
        }
        if (creditScore < 600) {
            failureMsg = DENIED_MSG;
            return false;
        }
        return true;
    }

    public String getFailureMsg() {
        return failureMsg;
    }
}
