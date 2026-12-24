# White-Box Test Cases & Coverage Summary (Section B — Member 2)

- **Role:** Member 2 — White-Box Testing & Code Coverage
- **Framework & Tools:** JUnit 5 (`5.10.2`), JaCoCo Maven Plugin (`0.8.12`), Java 17
- **Target Classes:**
  - [Account.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/Account.java) (All 10 methods: constructors, `deposit`, `withdraw`, `transfer`, `updateStatus`, `getBalance`, `getStatus`, `setStatus`, `getAccountNumber`)
  - [TransactionProcessor.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/TransactionProcessor.java) (`validateTransactionMetrics`)
- **Test Suites:**
  - [AccountWhiteBoxTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/AccountWhiteBoxTest.java)
  - [TransactionProcessorTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/TransactionProcessorTest.java)
- **Execution Command:** `mvn -f SW-Testing\pom.xml test "-Dtest=AccountWhiteBoxTest,TransactionProcessorTest" jacoco:report`
- **Execution Result:** **41 / 41 Tests Passed** (`Failures: 0, Errors: 0, Skipped: 0`) — **100% Full Coverage** on all methods of `Account` and `TransactionProcessor.validateTransactionMetrics`.

---

## 1. `AccountWhiteBoxTest` (All Methods of `Account.java`)

### 1.1 `Account.deposit` & `Account.withdraw`

| Test ID | Test Method | Target Method | CFG Path / Branch Covered | Preconditions & Inputs | Expected Output | Actual Output | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **WB01** | `testDeposit_ClosedAccount_ReturnsFalse` | `Account.deposit` | **P1:** `N1->N2(T)->N4->N7` (`Closed == true`, short-circuit) | Balance `100.0`, Status `"Closed"`, `deposit(50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB02** | `testDeposit_NegativeAmount_ReturnsFalse` | `Account.deposit` | **P2:** `N1->N2(F)->N3(T)->N4->N7` (`Closed == false`, `amount <= 0` negative) | Balance `100.0`, Status `"Verified"`, `deposit(-50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB03** | `testDeposit_ZeroAmount_ReturnsFalse` | `Account.deposit` | **P2:** `N1->N2(F)->N3(T)->N4->N7` (`Closed == false`, `amount <= 0` zero boundary) | Balance `100.0`, Status `"Verified"`, `deposit(0.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB04** | `testDeposit_VerifiedPositiveAmount_ReturnsTrue` | `Account.deposit` | **P3:** `N1->N2(F)->N3(F)->N5->N6->N7` (`Closed == false`, `amount > 0`) | Balance `100.0`, Status `"Verified"`, `deposit(50.0)` | Returns `true`, Balance `150.0` | `true`, Balance `150.0` | **PASS** |
| **WB05** | `testDeposit_SuspendedPositiveAmount_ReturnsTrue` | `Account.deposit` | **P3:** `N1->N2(F)->N3(F)->N5->N6->N7` (`Suspended != Closed`, `amount > 0`) | Balance `100.0`, Status `"Suspended"`, `deposit(25.0)` | Returns `true`, Balance `125.0` | `true`, Balance `125.0` | **PASS** |
| **WB06** | `testWithdraw_ClosedAccount_ReturnsFalse` | `Account.withdraw` | **P1:** `N1->N2(T)->N6->N9` (`Closed == true`, short-circuit) | Balance `100.0`, Status `"Closed"`, `withdraw(50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB07** | `testWithdraw_SuspendedAccount_ReturnsFalse` | `Account.withdraw` | **P2:** `N1->N2(F)->N3(T)->N6->N9` (`Closed == false`, `Suspended == true`) | Balance `100.0`, Status `"Suspended"`, `withdraw(50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB08** | `testWithdraw_NegativeAmount_ReturnsFalse` | `Account.withdraw` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N6->N9` (`amount <= 0` negative) | Balance `100.0`, Status `"Verified"`, `withdraw(-50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB09** | `testWithdraw_ZeroAmount_ReturnsFalse` | `Account.withdraw` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N6->N9` (`amount <= 0` zero boundary) | Balance `100.0`, Status `"Verified"`, `withdraw(0.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB10** | `testWithdraw_OverdraftAmount_ReturnsFalse` | `Account.withdraw` | **P4:** `N1->N2(F)->N3(F)->N4(F)->N5(T)->N6->N9` (`amount > balance == true`) | Balance `100.0`, Status `"Verified"`, `withdraw(150.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB11** | `testWithdraw_VerifiedValidAmount_ReturnsTrue` | `Account.withdraw` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N5(F)->N7->N8->N9` (`amount < balance`) | Balance `100.0`, Status `"Verified"`, `withdraw(40.0)` | Returns `true`, Balance `60.0` | `true`, Balance `60.0` | **PASS** |
| **WB12** | `testWithdraw_ExactBalanceBoundary_ReturnsTrue` | `Account.withdraw` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N5(F)->N7->N8->N9` (`amount == balance` boundary) | Balance `100.0`, Status `"Verified"`, `withdraw(100.0)` | Returns `true`, Balance `0.0` | `true`, Balance `0.0` | **PASS** |

### 1.2 `Account.transfer`, `Account.updateStatus`, Constructors & Accessors

| Test ID | Test Method | Target Method | Branch / Condition Covered | Preconditions & Inputs | Expected Output | Actual Output | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **WB13** | `testTransfer_ClosedSourceAccount_ReturnsFalse` | `Account.transfer` | Line 40: `status.equals("Closed") == true` | Source `200.0` `"Closed"`, Target `50.0` `"Verified"`, `transfer(target, 50.0, 200.0)` | `false`, balances unchanged | `false`, unchanged | **PASS** |
| **WB14** | `testTransfer_SuspendedSourceAccount_ReturnsFalse` | `Account.transfer` | Line 40: `status.equals("Suspended") == true` | Source `200.0` `"Suspended"`, Target `50.0` `"Verified"`, `transfer(target, 50.0, 200.0)` | `false`, balances unchanged | `false`, unchanged | **PASS** |
| **WB15** | `testTransfer_NegativeAmount_ReturnsFalse` | `Account.transfer` | Line 43: `amount <= 0 == true` (negative) | Source `200.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, -10.0, 200.0)` | `false`, balances unchanged | `false`, unchanged | **PASS** |
| **WB16** | `testTransfer_ZeroAmount_ReturnsFalse` | `Account.transfer` | Line 43: `amount <= 0 == true` (zero boundary) | Source `200.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 0.0, 200.0)` | `false`, balances unchanged | `false`, unchanged | **PASS** |
| **WB17** | `testTransfer_ExceedsTransferLimit_ReturnsFalse` | `Account.transfer` | Line 43: `amount > transferLimit == true` | Source `500.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 250.0, 200.0)` | `false`, balances unchanged | `false`, unchanged | **PASS** |
| **WB18** | `testTransfer_ExceedsBalance_ReturnsFalse` | `Account.transfer` | Line 43: `amount > balance == true` | Source `100.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 150.0, 500.0)` | `false`, balances unchanged | `false`, unchanged | **PASS** |
| **WB19** | `testTransfer_NullTargetAccount_ReturnsFalse` | `Account.transfer` | Line 46: `targetAccount == null` | Source `200.0` `"Verified"`, `transfer(null, 50.0, 200.0)` | `false`, source unchanged | `false`, unchanged | **PASS** |
| **WB20** | `testTransfer_ClosedTargetAccount_ReturnsFalse` | `Account.transfer` | Line 46: `targetAccount.getStatus().equals("Closed") == true` | Source `200.0` `"Verified"`, Target `50.0` `"Closed"`, `transfer(target, 50.0, 200.0)` | `false`, balances unchanged | `false`, unchanged | **PASS** |
| **WB21** | `testTransfer_ValidAmount_ReturnsTrue` | `Account.transfer` | Lines 40/43/46 all false -> executes transfer | Source `200.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 75.0, 200.0)` | `true`, Source `125.0`, Target `125.0` | `true`, `125.0` / `125.0` | **PASS** |
| **WB22** | `testTransfer_ExactLimitAndBalanceBoundary_ReturnsTrue` | `Account.transfer` | Line 43 boundary: `amount == transferLimit == balance` | Source `100.0` `"Verified"`, Target `0.0` `"Verified"`, `transfer(target, 100.0, 100.0)` | `true`, Source `0.0`, Target `100.0` | `true`, `0.0` / `100.0` | **PASS** |
| **WB23** | `testUpdateStatus_VerifyFromUnverified_TransitionsToVerified` | `Account.updateStatus` | `case "Verify"`, `status.equals("Unverified") == true` | Status `"Unverified"`, `updateStatus("Verify")` | Status `"Verified"` | `"Verified"` | **PASS** |
| **WB24** | `testUpdateStatus_VerifyFromVerified_RemainsUnchanged` | `Account.updateStatus` | `case "Verify"`, `status.equals("Unverified") == false` | Status `"Verified"`, `updateStatus("Verify")` | Status `"Verified"` | `"Verified"` | **PASS** |
| **WB25** | `testUpdateStatus_ViolationFromVerified_TransitionsToSuspended` | `Account.updateStatus` | `case "Violation"`, `status.equals("Verified") == true` | Status `"Verified"`, `updateStatus("Violation")` | Status `"Suspended"` | `"Suspended"` | **PASS** |
| **WB26** | `testUpdateStatus_ViolationFromUnverified_RemainsUnchanged` | `Account.updateStatus` | `case "Violation"`, `status.equals("Verified") == false` | Status `"Unverified"`, `updateStatus("Violation")` | Status `"Unverified"` | `"Unverified"` | **PASS** |
| **WB27** | `testUpdateStatus_AdminAction_TransitionsToClosed` | `Account.updateStatus` | `case "AdminAction"` | Status `"Verified"`, `updateStatus("AdminAction")` | Status `"Closed"` | `"Closed"` | **PASS** |
| **WB28** | `testUpdateStatus_AppealFromSuspended_TransitionsToVerified` | `Account.updateStatus` | `case "Appeal"`, `status.equals("Suspended") == true` | Status `"Suspended"`, `updateStatus("Appeal")` | Status `"Verified"` | `"Verified"` | **PASS** |
| **WB29** | `testUpdateStatus_AppealFromClosed_RemainsUnchanged` | `Account.updateStatus` | `case "Appeal"`, `status.equals("Suspended") == false` | Status `"Closed"`, `updateStatus("Appeal")` | Status `"Closed"` | `"Closed"` | **PASS** |
| **WB30** | `testUpdateStatus_InvalidTrigger_RemainsUnchanged` | `Account.updateStatus` | `default` branch | Status `"Verified"`, `updateStatus("InvalidTrigger")` | Status `"Verified"` | `"Verified"` | **PASS** |
| **WB31** | `testAccountNumberAndSetStatus` | Constructors / Accessors | `Account(String,double,String)`, `Account(double,String)`, `getAccountNumber()`, `setStatus()`, `getStatus()` | `"ACC-1234"`, default `"ACC-0000"`, `setStatus("Suspended")` | `"ACC-1234"`, `"ACC-0000"`, `"Suspended"` | All matched | **PASS** |

---

## 2. `TransactionProcessorTest` (`TransactionProcessor.validateTransactionMetrics`)

| Test ID | Test Method | CFG Path / Branch Covered | Inputs (`amount, balance, status, creditScore`) | Expected Output | Actual Output | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **WB32** | `testClosedAccount` | **P1:** `N1->N2(T)->N8->N10` (`Closed == true`, Line 7) | `(50.0, 1000.0, "Closed", 750)` | `false` | `false` | **PASS** |
| **WB33** | `testNegativeAmount` | **P2:** `N1->N2(F)->N3(T)->N8->N10` (`amount <= 0` negative, Line 10) | `(-50.0, 1000.0, "Verified", 750)` | `false` | `false` | **PASS** |
| **WB34** | `testZeroAmount` | **P2:** `N1->N2(F)->N3(T)->N8->N10` (`amount <= 0` zero boundary, Line 10) | `(0.0, 1000.0, "Verified", 750)` | `false` | `false` | **PASS** |
| **WB35** | `testSuspendedOver100` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N5(T)->N8->N10` (`Suspended && amount > 100.0`, Line 13) | `(150.0, 1000.0, "Suspended", 750)` | `false` | `false` | **PASS** |
| **WB36** | `testSuspendedAt100Boundary` | **P7:** `N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(F)->N9->N10` (`amount == 100.0` boundary, Lines 13 & 16) | `(100.0, 1000.0, "Suspended", 700)` | `true` | `true` | **PASS** |
| **WB37** | `testSuspendedLowCreditUnder100` | `N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(T)->N7(F)->N9->N10` (`Suspended`, `amount <= 100`, `creditScore < 600`, `amount <= 500`) | `(50.0, 1000.0, "Suspended", 500)` | `true` | `true` | **PASS** |
| **WB38** | `testLowCreditOver500` | **P4:** `N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(T)->N8->N10` (`creditScore < 600 && amount > 500.0`, Line 16) | `(600.0, 1000.0, "Verified", 550)` | `false` | `false` | **PASS** |
| **WB39** | `testLowCreditAt500Boundary` | **P6:** `N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(F)->N9->N10` (`creditScore < 600`, `amount == 500.0` boundary, Line 16) | `(500.0, 1000.0, "Verified", 599)` | `true` | `true` | **PASS** |
| **WB40** | `testCreditScoreAt600Boundary` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10` (`creditScore == 600` boundary, Line 16) | `(1000.0, 2000.0, "Verified", 600)` | `true` | `true` | **PASS** |
| **WB41** | `testValidTransaction` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10` (standard `Verified`, Lines 13 & 16 false) | `(250.0, 1000.0, "Verified", 750)` | `true` | `true` | **PASS** |

---

## 3. JaCoCo Coverage Summary

Measured from [jacoco.xml](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/target/site/jacoco/jacoco.xml) (full report exported to [3_Code_Coverage_Report.pdf](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/docs/3_Code_Coverage_Report.pdf)):

| Method | Instructions | Branches | Lines | Cyclomatic Complexity |
| :--- | :---: | :---: | :---: | :---: |
| `Account(String, double, String)` | `12 / 12` (**100%**) | — | `5 / 5` (**100%**) | `1 / 1` ($V(G) = 1$) |
| `Account(double, String)` | `6 / 6` (**100%**) | — | `2 / 2` (**100%**) | `1 / 1` ($V(G) = 1$) |
| `Account.deposit(double)` | `19 / 19` (**100%**) | `4 / 4` (**100%**) | `4 / 4` (**100%**) | `3 / 3` ($V(G) = 3$) |
| `Account.withdraw(double)` | `31 / 31` (**100%**) | `8 / 8` (**100%**) | `6 / 6` (**100%**) | `5 / 5` ($V(G) = 5$) |
| `Account.transfer(Account, double, double)` | `48 / 48` (**100%**) | `14 / 14` (**100%**) | `9 / 9` (**100%**) | `8 / 8` ($V(G) = 8$) |
| `Account.updateStatus(String)` | `40 / 40` (**100%**) | `11 / 11` (**100%**) | `7 / 7` (**100%**) | `8 / 8` ($V(G) = 8$) |
| `Account.getBalance()` | `3 / 3` (**100%**) | — | `1 / 1` (**100%**) | `1 / 1` ($V(G) = 1$) |
| `Account.getStatus()` | `3 / 3` (**100%**) | — | `1 / 1` (**100%**) | `1 / 1` ($V(G) = 1$) |
| `Account.setStatus(String)` | `4 / 4` (**100%**) | — | `2 / 2` (**100%**) | `1 / 1` ($V(G) = 1$) |
| `Account.getAccountNumber()` | `3 / 3` (**100%**) | — | `1 / 1` (**100%**) | `1 / 1` ($V(G) = 1$) |
| **`com.bank.Account` Class Total (10 / 10 Methods)** | **`169 / 169` (100%)** | **`37 / 37` (100%)** | **`38 / 38` (100%)** | **`30 / 30` (100%)** |
| `TransactionProcessor.validateTransactionMetrics(...)` | `33 / 33` (**100%**) | `12 / 12` (**100%**) | `9 / 9` (**100%**) | `7 / 7` ($V(G) = 7$) |
| **Combined Total (All Tested Methods)** | **`202 / 202` (100%)** | **`49 / 49` (100%)** | **`47 / 47` (100%)** | **`37 / 37` (100%)** |
