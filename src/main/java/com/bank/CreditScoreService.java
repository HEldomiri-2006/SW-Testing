package com.bank;

public class CreditScoreService {
    private final String INVALID_SCORE_MSG = "Invalid credit score. Score must be between 300 and 850.";
    private final int MIN_CREDIT_SCORE = 300;
    private final int MAX_CREDIT_SCORE = 850;
    private final String DENIED_MSG = "Transaction denied: Credit score below 600 threshold for high-value requests.";
    private String failureMsg = "";

    // Starter stub class for TDD credit score evaluation
    public boolean checkCreditScore(int creditScore, double amount, String accountStatus){
        if ("Closed".equals(accountStatus) || "Suspended".equals(accountStatus))
            return false;
        if (creditScore < MIN_CREDIT_SCORE || creditScore > MAX_CREDIT_SCORE)
            throw new IllegalArgumentException(INVALID_SCORE_MSG);
        if ((amount <= 500 && "Verified".equals(accountStatus)) || (amount > 500 && creditScore >= 600))
            return true;
        failureMsg = DENIED_MSG;
        return false;
    }

    public String getFailureMsg() {
        return failureMsg;
    }

    public void setFailureMsg(String failureMsg) {
        this.failureMsg = failureMsg;
    }
}
