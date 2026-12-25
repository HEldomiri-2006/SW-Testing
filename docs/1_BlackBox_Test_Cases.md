# Section A Black-box testing of bank transactions

**Three defects affected 3 of 39 scenarios.** Unverified accounts could deposit and withdraw money. Two transfers that were each within the transaction limit exceeded the daily limit by one cent. The application accepted both and moved the money.

[AccountBlackBoxTest.java](../src/test/java/com/bank/blackbox/AccountBlackBoxTest.java) ran on branch `blackbox` at commit `9f608fa`. JUnit reported **90 passed, 7 failed, 0 errors and 0 skipped**. Each scenario groups separate checks for the result and each affected balance.

| Technique | Scenarios | Checks | Passed | Failed |
|---|---:|---:|---:|---:|
| Equivalence partitioning (EP) | 18 | 43 | 39 | 4 |
| Boundary value analysis (BVA) | 21 | 54 | 51 | 3 |
| **Total** | **39** | **97** | **90** | **7** |

## Defects

| ID | Scenario | Expected behavior | Observed behavior | Failed checks |
|---|---|---|---|---:|
| BB-01 | EP03, deposit 25 into an Unverified account | Reject and retain 100 | Accepted, balance rose to 125 | 2 |
| BB-02 | EP08, withdraw 25 from an Unverified account | Reject and retain 100 | Accepted, balance fell to 75 | 2 |
| BB-03 | BVA21, transfer 600 then 400.01 on the same day | Reject the second request and retain the first transfer | Both succeeded, sending 1,000.01 in total | 3 |

The first two defects let a client transact before verification. BB-03 lets a sender exceed the daily cap by splitting a payment. The single-transfer limit passed all three boundary checks in BVA16 through BVA18.

## Test basis and conventions

- The Fall 2026 term project PDF gives deposit and withdrawal examples on page 5, account actions on page 8 and the Section A deliverables on page 9.
- The Fall 2026 project guidelines specify positive amounts in Section 2, prohibit Unverified deposits and withdrawals in Section 3, and cap transfers at 1,000 USD per transaction and per day in Section 4.
- **Suspended deposits are ambiguous.** EP02 follows the dashboard rule in Section 2, which disables withdrawals and transfers. Section 3 describes Suspended accounts as view-only. If that description also prohibits deposits, EP02 needs a different expected result.
- All amounts are in USD. Each row starts with fresh accounts. Balances are shown to the nearest cent. The tests compare them with a tolerance of 0.000001. For passing checks, the actual column reports the matched value.

## Equivalence partitioning

The tests vary one condition at a time. An amount of 25 isolates account status. A negative amount, an overdraft and a transfer above the cap represent separate invalid partitions.

### Deposits

The account starts with 100.00. Outcomes show the return value and final balance.

| ID | Status | Amount | Expected | Actual | Result |
|---|---|---:|---|---|---|
| EP01 | Verified | 25.00 | true / 125.00 | true / 125.00 | Pass |
| EP02 | Suspended | 25.00 | true / 125.00 | true / 125.00 | Pass |
| EP03 | Unverified | 25.00 | false / 100.00 | true / 125.00 | **Fail BB-01** |
| EP04 | Closed | 25.00 | false / 100.00 | false / 100.00 | Pass |
| EP05 | Verified | -50.00 | false / 100.00 | false / 100.00 | Pass |

### Withdrawals

The account starts with 100.00. Outcomes show the return value and final balance.

| ID | Status | Amount | Expected | Actual | Result |
|---|---|---:|---|---|---|
| EP06 | Verified | 25.00 | true / 75.00 | true / 75.00 | Pass |
| EP07 | Suspended | 25.00 | false / 100.00 | false / 100.00 | Pass |
| EP08 | Unverified | 25.00 | false / 100.00 | true / 75.00 | **Fail BB-02** |
| EP09 | Closed | 25.00 | false / 100.00 | false / 100.00 | Pass |
| EP10 | Verified | -50.00 | false / 100.00 | false / 100.00 | Pass |
| EP11 | Verified | 150.00 | false / 100.00 | false / 100.00 | Pass |

### Single transfers

The recipient starts with 50.00. Outcomes show the return value, then sender and recipient balances in that order.

| ID | Sender / recipient status | Sender start | Amount | Expected | Actual | Result |
|---|---|---:|---:|---|---|---|
| EP12 | Verified / Verified | 100.00 | 25.00 | true / 75.00 / 75.00 | true / 75.00 / 75.00 | Pass |
| EP13 | Suspended / Verified | 100.00 | 25.00 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| EP14 | Closed / Verified | 100.00 | 25.00 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| EP15 | Verified / Closed | 100.00 | 25.00 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| EP16 | Verified / Verified | 100.00 | -50.00 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| EP17 | Verified / Verified | 100.00 | 150.00 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| EP18 | Verified / Verified | 2000.00 | 1500.00 | false / 2000.00 / 50.00 | false / 2000.00 / 50.00 | Pass |

## Boundary value analysis

All accounts are Verified. The tests use one cent below, at and above zero, the available balance and the transfer limit. A starting balance of 2,000 isolates the transfer cap from insufficient funds.

### Deposits

The account starts with 100.00. Outcomes show the return value and final balance.

| ID | Amount | Expected | Actual | Result |
|---|---:|---|---|---|
| BVA01 | -0.01 | false / 100.00 | false / 100.00 | Pass |
| BVA02 | 0.00 | false / 100.00 | false / 100.00 | Pass |
| BVA03 | 0.01 | true / 100.01 | true / 100.01 | Pass |

### Withdrawals

The account starts with 100.00. Outcomes show the return value and final balance.

| ID | Amount | Expected | Actual | Result |
|---|---:|---|---|---|
| BVA04 | -0.01 | false / 100.00 | false / 100.00 | Pass |
| BVA05 | 0.00 | false / 100.00 | false / 100.00 | Pass |
| BVA06 | 0.01 | true / 99.99 | true / 99.99 | Pass |
| BVA07 | 99.99 | true / 0.01 | true / 0.01 | Pass |
| BVA08 | 100.00 | true / 0.00 | true / 0.00 | Pass |
| BVA09 | 100.01 | false / 100.00 | false / 100.00 | Pass |

### Single transfers

The recipient starts with 50.00. Outcomes show the return value, then sender and recipient balances in that order.

| ID | Sender start | Amount | Expected | Actual | Result |
|---|---:|---:|---|---|---|
| BVA10 | 100.00 | -0.01 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| BVA11 | 100.00 | 0.00 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| BVA12 | 100.00 | 0.01 | true / 99.99 / 50.01 | true / 99.99 / 50.01 | Pass |
| BVA13 | 100.00 | 99.99 | true / 0.01 / 149.99 | true / 0.01 / 149.99 | Pass |
| BVA14 | 100.00 | 100.00 | true / 0.00 / 150.00 | true / 0.00 / 150.00 | Pass |
| BVA15 | 100.00 | 100.01 | false / 100.00 / 50.00 | false / 100.00 / 50.00 | Pass |
| BVA16 | 2000.00 | 999.99 | true / 1000.01 / 1049.99 | true / 1000.01 / 1049.99 | Pass |
| BVA17 | 2000.00 | 1000.00 | true / 1000.00 / 1050.00 | true / 1000.00 / 1050.00 | Pass |
| BVA18 | 2000.00 | 1000.01 | false / 2000.00 / 50.00 | false / 2000.00 / 50.00 | Pass |

### Cumulative daily transfers

Each row calls `ClientController.handleTransfer` twice with the same accounts and controller. ACC-1001 starts with 2,000.00 and ACC-1002 with 50.00. The first transfer of 600.00 leaves balances of 1,400.00 and 650.00. The table shows the second response and both final balances in sender / recipient order.

| ID | Second amount | Requested daily total | Expected | Actual | Result |
|---|---:|---:|---|---|---|
| BVA19 | 399.99 | 999.99 | Success / 1000.01 / 1049.99 | Success / 1000.01 / 1049.99 | Pass |
| BVA20 | 400.00 | 1000.00 | Success / 1000.00 / 1050.00 | Success / 1000.00 / 1050.00 | Pass |
| BVA21 | 400.01 | 1000.01 | Failure / 1400.00 / 650.00 | Success / 999.99 / 1050.01 | **Fail BB-03** |

The expected failure message was `Transfer failed: Check status, balance, or transfer limit ($1,000.00)`. The controller returned `Transfer successful` in all three scenarios. This suite checks same-day totals only. It does not test a reset at midnight.

## Reproducing the findings

Run the following command from the project root with Java 17 or later and Maven.

```sh
mvn test "-Dtest=AccountBlackBoxTest"
```

At the tested commit Maven reports a failed build because seven assertions fail. The Surefire report is in `target/surefire-reports/com.bank.blackbox.AccountBlackBoxTest.txt`. The failing inputs are the third CSV row of each method below.

| Defect | JUnit methods |
|---|---|
| BB-01 | `epDepositResult`, `epBalanceAfterDeposit` |
| BB-02 | `epWithdrawalResult`, `epBalanceAfterWithdrawal` |
| BB-03 | `bvaDailyTransferResult`, `bvaDailySenderBalance`, `bvaDailyReceiverBalance` |
