# Section B. White-box testing

I tested the implemented control-flow paths and branches of `Account` and `TransactionProcessor.validateTransactionMetrics`, then aligned the white-box test oracle with the state-diagram assumptions in `AccountStateTest` and `AccountGuardConditionTest` against the unmodified source code.

- **Role:** Member 2 — White-Box Testing & Code Coverage
- **Framework & Tools:** JUnit 5 (`5.10.2`), JaCoCo Maven Plugin (`0.8.12`), Java 17 (compiled with JDK 25 release 17)
- **Target Classes:**
  - [Account.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/Account.java) (12 methods total; 11 covered at 100%, `getCreditScore()` untouched by white-box tests)
  - [TransactionProcessor.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/TransactionProcessor.java) (`validateTransactionMetrics`)
- **Test Suites:**
  - [AccountWhiteBoxTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/AccountWhiteBoxTest.java)
  - [TransactionProcessorTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/TransactionProcessorTest.java)
- **Execution Command:** `$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"; & "C:\Users\AHash\AppData\Local\Programs\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd" -o -f SW-Testing\pom.xml test "-Dtest=AccountWhiteBoxTest,TransactionProcessorTest" "-Dmaven.test.failure.ignore=true" jacoco:report`
- **Execution Result:** **55 tests run — 40 passed, 15 failed, 0 errors, 0 skipped.** All 15 failures are expected defect/observation catches exposing missing state-diagram checks and guard conditions in the unmodified `Account.java` and `TransactionProcessor.java`.

> **State-diagram alignment note:** Original branch-coverage tests (`WB01`–`WB04`, `WB06`–`WB41`) still execute every implemented branch and pass (100% branch coverage). Updating `WB05` and adding `WB42`–`WB55` aligns the white-box oracle with the state diagram (`TX01`, `TX04`, `TX13`–`TX15`, `ST18`–`ST19`, `GC01`–`GC07`), proving that 100% code coverage alone does not catch missing specification branches.

---

## 1. Results & findings

On 25 December 2026, I ran the two Section B white-box test classes against the unmodified `com.bank.Account` and `com.bank.TransactionProcessor`.

| JUnit class | Tests | Passed | Failed | Errors | Skipped |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `AccountWhiteBoxTest` | 44 | 30 | 14 | 0 | 0 |
| `TransactionProcessorTest` | 11 | 10 | 1 | 0 | 0 |
| **Total** | **55** | **40** | **15** | **0** | **0** |

### Findings from the failed tests

The 15 failures expose missing validation rules and guard conditions when compared against the state diagram reference. `WB49`–`WB54` (`GC02`–`GC07`) share the same single-argument API limitation and are grouped under `DEF-06`.

| ID | White-box IDs | State ref | Observed behavior | Cause or limitation |
| :--- | :--- | :--- | :--- | :--- |
| **DEF-01** | WB42 | TX01 | An `Unverified` deposit raised the balance from `100.0` to `150.0`. | `Account.deposit` checks only `Closed` and `amount <= 0`; it omits the `Unverified` check. |
| **DEF-02** | WB43 | TX04 | An `Unverified` withdrawal reduced the balance from `100.0` to `50.0`. | `Account.withdraw` checks `Closed` and `Suspended`, but omits `Unverified`. |
| **DEF-03** | WB46 | ST18 | A `Closed` account reopened as `Verified` via `setStatus`. | `setStatus` overwrites the terminal state without validation. |
| **DEF-04** | WB47 | ST19 | An `Unverified` account jumped directly to `Suspended` via `setStatus`. | `setStatus` bypasses verification and the `Violation` event. |
| **DEF-05** | WB48 | GC01 | The constructor accepted a blank account number (`""`). | No onboarding validation is implemented in `Account` constructors. |
| **DEF-06** | WB49–WB54 | GC02–GC07 | All six state transitions executed with only a trigger string and no evidence/approval. | `updateStatus(String)` has no guard parameters or external approval check. |
| **OBS-01** | WB05 | TX13 | A `Suspended` deposit returned `true` and raised the balance from `100.0` to `125.0`. | `Account.deposit` does not treat `Suspended` as view-only (blocks only `Closed`). |
| **OBS-02** | WB44 | TX14 | An `Unverified` sender transferred `50.0` (`200.0` → `150.0`, target `50.0` → `100.0`). | `Account.transfer` blocks `Closed` and `Suspended` senders, not `Unverified`. |
| **OBS-03** | WB45 | TX15 | An `Unverified` recipient received `50.0` (`200.0` → `150.0`, target `50.0` → `100.0`). | `Account.transfer` blocks only `null` or `Closed` recipients, not `Unverified`. |
| **OBS-04** | WB55 | Unverified rule | `TransactionProcessor.validateTransactionMetrics(50, 1000, "Unverified", 750)` returned `true`. | `validateTransactionMetrics` checks `Closed`, `amount <= 0`, `Suspended && amount > 100`, and `creditScore < 600 && amount > 500`, but omits `Unverified`. |

### Why `WB23`/`WB25`/`WB27`/`WB28` pass while `WB49`–`WB54` fail

Both sets call the same one-argument `updateStatus(String)` method with the same trigger names. `WB23`–`WB30` assume required approvals were already checked before calling `updateStatus` (covering all `switch` branches for post-approval transitions, matching `ST01`–`ST17`). `WB49`–`WB54` (`GC02`–`GC07`) represent calls made *without* KYC approval, violation evidence, closure reason, or appeal approval/payment. Because `updateStatus(String)` cannot verify those guards on its own, both outcomes cannot pass simultaneously until the API enforces guard conditions.

---

## 2. `AccountWhiteBoxTest` (All Tested Methods of `Account.java`)

### 2.1 `Account.deposit` & `Account.withdraw`

| Test ID | Test Method | Target Method | CFG Path / State Ref | Preconditions & Inputs | Expected Output | Actual Output | Result |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **WB01** | `testDeposit_ClosedAccount_ReturnsFalse` | `Account.deposit` | **P1:** `N1->N2(T)->N4->N7` (`Closed == true`, short-circuit) | Balance `100.0`, Status `"Closed"`, `deposit(50.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB02** | `testDeposit_NegativeAmount_ReturnsFalse` | `Account.deposit` | **P2:** `N1->N2(F)->N3(T)->N4->N7` (`amount <= 0` negative) | Balance `100.0`, Status `"Verified"`, `deposit(-50.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB03** | `testDeposit_ZeroAmount_ReturnsFalse` | `Account.deposit` | **P2:** `N1->N2(F)->N3(T)->N4->N7` (`amount <= 0` zero boundary) | Balance `100.0`, Status `"Verified"`, `deposit(0.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB04** | `testDeposit_VerifiedPositiveAmount_ReturnsTrue` | `Account.deposit` | **P3:** `N1->N2(F)->N3(F)->N5->N6->N7` (`Closed == false`, `amount > 0`) | Balance `100.0`, Status `"Verified"`, `deposit(50.0)` | `true`, Balance `150.0` | `true`, Balance `150.0` | **Pass** |
| **WB05** | `testDeposit_SuspendedAccount_ReturnsFalse` | `Account.deposit` | **P3 (fall-through) / TX13** (`OBS-01`: view-only assumption) | Balance `100.0`, Status `"Suspended"`, `deposit(25.0)` | `false`, Balance `100.0` | `true`, Balance `125.0` | **Fail** |
| **WB42** | `testDeposit_UnverifiedAccount_ReturnsFalse` | `Account.deposit` | **Missing branch / TX01** (`DEF-01`: Unverified blocked) | Balance `100.0`, Status `"Unverified"`, `deposit(50.0)` | `false`, Balance `100.0` | `true`, Balance `150.0` | **Fail** |
| **WB06** | `testWithdraw_ClosedAccount_ReturnsFalse` | `Account.withdraw` | **P1:** `N1->N2(T)->N6->N9` (`Closed == true`, short-circuit) | Balance `100.0`, Status `"Closed"`, `withdraw(50.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB07** | `testWithdraw_SuspendedAccount_ReturnsFalse` | `Account.withdraw` | **P2:** `N1->N2(F)->N3(T)->N6->N9` (`Suspended == true`) | Balance `100.0`, Status `"Suspended"`, `withdraw(50.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB08** | `testWithdraw_NegativeAmount_ReturnsFalse` | `Account.withdraw` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N6->N9` (`amount <= 0` negative) | Balance `100.0`, Status `"Verified"`, `withdraw(-50.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB09** | `testWithdraw_ZeroAmount_ReturnsFalse` | `Account.withdraw` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N6->N9` (`amount <= 0` zero boundary) | Balance `100.0`, Status `"Verified"`, `withdraw(0.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB10** | `testWithdraw_OverdraftAmount_ReturnsFalse` | `Account.withdraw` | **P4:** `N1->N2(F)->N3(F)->N4(F)->N5(T)->N6->N9` (`amount > balance`) | Balance `100.0`, Status `"Verified"`, `withdraw(150.0)` | `false`, Balance `100.0` | `false`, Balance `100.0` | **Pass** |
| **WB11** | `testWithdraw_VerifiedValidAmount_ReturnsTrue` | `Account.withdraw` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N5(F)->N7->N8->N9` (`amount < balance`) | Balance `100.0`, Status `"Verified"`, `withdraw(40.0)` | `true`, Balance `60.0` | `true`, Balance `60.0` | **Pass** |
| **WB12** | `testWithdraw_ExactBalanceBoundary_ReturnsTrue` | `Account.withdraw` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N5(F)->N7->N8->N9` (`amount == balance`) | Balance `100.0`, Status `"Verified"`, `withdraw(100.0)` | `true`, Balance `0.0` | `true`, Balance `0.0` | **Pass** |
| **WB43** | `testWithdraw_UnverifiedAccount_ReturnsFalse` | `Account.withdraw` | **Missing branch / TX04** (`DEF-02`: Unverified blocked) | Balance `100.0`, Status `"Unverified"`, `withdraw(50.0)` | `false`, Balance `100.0` | `true`, Balance `50.0` | **Fail** |

### 2.2 `Account.transfer`, `Account.updateStatus`, Constructors & Accessors

| Test ID | Test Method | Target Method | Branch / State Ref | Preconditions & Inputs | Expected Output | Actual Output | Result |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **WB13** | `testTransfer_ClosedSourceAccount_ReturnsFalse` | `Account.transfer` | Source `status.equals("Closed") == true` | Source `200.0` `"Closed"`, Target `50.0` `"Verified"`, `transfer(target, 50.0, 200.0)` | `false`, `200.0` / `50.0` | `false`, `200.0` / `50.0` | **Pass** |
| **WB14** | `testTransfer_SuspendedSourceAccount_ReturnsFalse` | `Account.transfer` | Source `status.equals("Suspended") == true` | Source `200.0` `"Suspended"`, Target `50.0` `"Verified"`, `transfer(target, 50.0, 200.0)` | `false`, `200.0` / `50.0` | `false`, `200.0` / `50.0` | **Pass** |
| **WB15** | `testTransfer_NegativeAmount_ReturnsFalse` | `Account.transfer` | `amount <= 0 == true` (negative) | Source `200.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, -10.0, 200.0)` | `false`, `200.0` / `50.0` | `false`, `200.0` / `50.0` | **Pass** |
| **WB16** | `testTransfer_ZeroAmount_ReturnsFalse` | `Account.transfer` | `amount <= 0 == true` (zero boundary) | Source `200.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 0.0, 200.0)` | `false`, `200.0` / `50.0` | `false`, `200.0` / `50.0` | **Pass** |
| **WB17** | `testTransfer_ExceedsTransferLimit_ReturnsFalse` | `Account.transfer` | `amount > transferLimit == true` | Source `500.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 250.0, 200.0)` | `false`, `500.0` / `50.0` | `false`, `500.0` / `50.0` | **Pass** |
| **WB18** | `testTransfer_ExceedsBalance_ReturnsFalse` | `Account.transfer` | `amount > balance == true` | Source `100.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 150.0, 500.0)` | `false`, `100.0` / `50.0` | `false`, `100.0` / `50.0` | **Pass** |
| **WB19** | `testTransfer_NullTargetAccount_ReturnsFalse` | `Account.transfer` | `targetAccount == null` | Source `200.0` `"Verified"`, `transfer(null, 50.0, 200.0)` | `false`, source `200.0` | `false`, source `200.0` | **Pass** |
| **WB20** | `testTransfer_ClosedTargetAccount_ReturnsFalse` | `Account.transfer` | `targetAccount.getStatus().equals("Closed") == true` | Source `200.0` `"Verified"`, Target `50.0` `"Closed"`, `transfer(target, 50.0, 200.0)` | `false`, `200.0` / `50.0` | `false`, `200.0` / `50.0` | **Pass** |
| **WB21** | `testTransfer_ValidAmount_ReturnsTrue` | `Account.transfer` | All guard checks false → executes transfer | Source `200.0` `"Verified"`, Target `50.0` `"Verified"`, `transfer(target, 75.0, 200.0)` | `true`, `125.0` / `125.0` | `true`, `125.0` / `125.0` | **Pass** |
| **WB22** | `testTransfer_ExactLimitAndBalanceBoundary_ReturnsTrue` | `Account.transfer` | Boundary: `amount == transferLimit == balance` | Source `100.0` `"Verified"`, Target `0.0` `"Verified"`, `transfer(target, 100.0, 100.0)` | `true`, `0.0` / `100.0` | `true`, `0.0` / `100.0` | **Pass** |
| **WB44** | `testTransfer_UnverifiedSourceAccount_ReturnsFalse` | `Account.transfer` | **Missing branch / TX14** (`OBS-02`: Unverified sender) | Source `200.0` `"Unverified"`, Target `50.0` `"Verified"`, `transfer(target, 50.0, 200.0)` | `false`, `200.0` / `50.0` | `true`, `150.0` / `100.0` | **Fail** |
| **WB45** | `testTransfer_UnverifiedTargetAccount_ReturnsFalse` | `Account.transfer` | **Missing branch / TX15** (`OBS-03`: Unverified target) | Source `200.0` `"Verified"`, Target `50.0` `"Unverified"`, `transfer(target, 50.0, 200.0)` | `false`, `200.0` / `50.0` | `true`, `150.0` / `100.0` | **Fail** |
| **WB23** | `testUpdateStatus_VerifyFromUnverified_TransitionsToVerified` | `Account.updateStatus` | `case "Verify"`, `status == "Unverified"` (T) / post-approval | Status `"Unverified"`, `updateStatus("Verify")` | `"Verified"` | `"Verified"` | **Pass** |
| **WB24** | `testUpdateStatus_VerifyFromVerified_RemainsUnchanged` | `Account.updateStatus` | `case "Verify"`, `status == "Unverified"` (F) | Status `"Verified"`, `updateStatus("Verify")` | `"Verified"` | `"Verified"` | **Pass** |
| **WB25** | `testUpdateStatus_ViolationFromVerified_TransitionsToSuspended` | `Account.updateStatus` | `case "Violation"`, `status == "Verified"` (T) / post-approval | Status `"Verified"`, `updateStatus("Violation")` | `"Suspended"` | `"Suspended"` | **Pass** |
| **WB26** | `testUpdateStatus_ViolationFromUnverified_RemainsUnchanged` | `Account.updateStatus` | `case "Violation"`, `status == "Verified"` (F) | Status `"Unverified"`, `updateStatus("Violation")` | `"Unverified"` | `"Unverified"` | **Pass** |
| **WB27** | `testUpdateStatus_AdminAction_TransitionsToClosed` | `Account.updateStatus` | `case "AdminAction"` / post-approval | Status `"Verified"`, `updateStatus("AdminAction")` | `"Closed"` | `"Closed"` | **Pass** |
| **WB28** | `testUpdateStatus_AppealFromSuspended_TransitionsToVerified` | `Account.updateStatus` | `case "Appeal"`, `status == "Suspended"` (T) / post-approval | Status `"Suspended"`, `updateStatus("Appeal")` | `"Verified"` | `"Verified"` | **Pass** |
| **WB29** | `testUpdateStatus_AppealFromClosed_RemainsUnchanged` | `Account.updateStatus` | `case "Appeal"`, `status == "Suspended"` (F) | Status `"Closed"`, `updateStatus("Appeal")` | `"Closed"` | `"Closed"` | **Pass** |
| **WB30** | `testUpdateStatus_InvalidTrigger_RemainsUnchanged` | `Account.updateStatus` | `default` branch | Status `"Verified"`, `updateStatus("InvalidTrigger")` | `"Verified"` | `"Verified"` | **Pass** |
| **WB31** | `testAccountNumberAndSetStatus` | Constructors / Accessors | `Account(String,double,String)`, `Account(double,String)`, `getAccountNumber()`, `setStatus()`, `getStatus()` | `"ACC-1234"`, default `"ACC-0000"`, `setStatus("Suspended")` | `"ACC-1234"`, `"ACC-0000"`, `"Suspended"` | All matched | **Pass** |

### 2.3 Direct `setStatus` Illegal Transitions (`ST18`–`ST19`) & Guard Conditions (`GC01`–`GC07`)

| Test ID | Test Method | Target Method | State Ref / Finding | Preconditions & Inputs | Expected Output | Actual Output | Result |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **WB46** | `testSetStatus_ClosedCannotReopen_RemainsClosed` | `Account.setStatus` | **ST18** (`DEF-03`) | Status `"Closed"`, `setStatus("Verified")` | Status `"Closed"` | Status `"Verified"` | **Fail** |
| **WB47** | `testSetStatus_UnverifiedCannotSuspend_RemainsUnverified` | `Account.setStatus` | **ST19** (`DEF-04`) | Status `"Unverified"`, `setStatus("Suspended")` | Status `"Unverified"` | Status `"Suspended"` | **Fail** |
| **WB48** | `testConstructor_BlankAccountNumber_ThrowsIllegalArgumentException` | `Account(String,double,String)` | **GC01 / T1** (`DEF-05`) | `new Account("", 100.0, "Unverified")` | Throws `IllegalArgumentException` | Created without exception | **Fail** |
| **WB49** | `testUpdateStatus_VerifyWithoutKycApproval_RemainsUnverified` | `Account.updateStatus` | **GC02 / T2** (`DEF-06`) | Status `"Unverified"`, `updateStatus("Verify")` (no KYC proof) | Status `"Unverified"` | Status `"Verified"` | **Fail** |
| **WB50** | `testUpdateStatus_AdminActionFromUnverifiedWithoutReason_RemainsUnverified` | `Account.updateStatus` | **GC03 / T3** (`DEF-06`) | Status `"Unverified"`, `updateStatus("AdminAction")` (no reason) | Status `"Unverified"` | Status `"Closed"` | **Fail** |
| **WB51** | `testUpdateStatus_ViolationWithoutEvidence_RemainsVerified` | `Account.updateStatus` | **GC04 / T4** (`DEF-06`) | Status `"Verified"`, `updateStatus("Violation")` (no evidence) | Status `"Verified"` | Status `"Suspended"` | **Fail** |
| **WB52** | `testUpdateStatus_AdminActionFromVerifiedWithoutReason_RemainsVerified` | `Account.updateStatus` | **GC05 / T5** (`DEF-06`) | Status `"Verified"`, `updateStatus("AdminAction")` (no reason) | Status `"Verified"` | Status `"Closed"` | **Fail** |
| **WB53** | `testUpdateStatus_AppealWithoutApproval_RemainsSuspended` | `Account.updateStatus` | **GC06 / T6** (`DEF-06`) | Status `"Suspended"`, `updateStatus("Appeal")` (no approval/fee) | Status `"Suspended"` | Status `"Verified"` | **Fail** |
| **WB54** | `testUpdateStatus_AdminActionFromSuspendedWithoutReason_RemainsSuspended` | `Account.updateStatus` | **GC07 / T7** (`DEF-06`) | Status `"Suspended"`, `updateStatus("AdminAction")` (no reason) | Status `"Suspended"` | Status `"Closed"` | **Fail** |

---

## 3. `TransactionProcessorTest` (`TransactionProcessor.validateTransactionMetrics`)

| Test ID | Test Method | CFG Path / State Ref | Inputs (`amount, balance, status, creditScore`) | Expected Output | Actual Output | Result |
| :--- | :--- | :--- | :--- | :---: | :---: | :---: |
| **WB32** | `testClosedAccount` | **P1:** `N1->N2(T)->N8->N10` (`Closed == true`) | `(50.0, 1000.0, "Closed", 750)` | `false` | `false` | **Pass** |
| **WB33** | `testNegativeAmount` | **P2:** `N1->N2(F)->N3(T)->N8->N10` (`amount <= 0` negative) | `(-50.0, 1000.0, "Verified", 750)` | `false` | `false` | **Pass** |
| **WB34** | `testZeroAmount` | **P2:** `N1->N2(F)->N3(T)->N8->N10` (`amount <= 0` zero boundary) | `(0.0, 1000.0, "Verified", 750)` | `false` | `false` | **Pass** |
| **WB35** | `testSuspendedOver100` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N5(T)->N8->N10` (`Suspended && amount > 100.0`) | `(150.0, 1000.0, "Suspended", 750)` | `false` | `false` | **Pass** |
| **WB36** | `testSuspendedAt100Boundary` | **P7:** `N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(F)->N9->N10` (`amount == 100.0` boundary) | `(100.0, 1000.0, "Suspended", 700)` | `true` | `true` | **Pass** |
| **WB37** | `testSuspendedLowCreditUnder100` | `N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(T)->N7(F)->N9->N10` (`Suspended`, `<= 100`, `< 600`) | `(50.0, 1000.0, "Suspended", 500)` | `true` | `true` | **Pass** |
| **WB38** | `testLowCreditOver500` | **P4:** `N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(T)->N8->N10` (`creditScore < 600 && amount > 500.0`) | `(600.0, 1000.0, "Verified", 550)` | `false` | `false` | **Pass** |
| **WB39** | `testLowCreditAt500Boundary` | **P6:** `N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(F)->N9->N10` (`amount == 500.0` boundary) | `(500.0, 1000.0, "Verified", 599)` | `true` | `true` | **Pass** |
| **WB40** | `testCreditScoreAt600Boundary` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10` (`creditScore == 600` boundary) | `(1000.0, 2000.0, "Verified", 600)` | `true` | `true` | **Pass** |
| **WB41** | `testValidTransaction` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10` (standard `Verified`) | `(250.0, 1000.0, "Verified", 750)` | `true` | `true` | **Pass** |
| **WB55** | `testUnverifiedAccount` | **Missing branch / Unverified rule** (`OBS-04`) | `(50.0, 1000.0, "Unverified", 750)` | `false` | `true` | **Fail** |

---

## 4. JaCoCo Coverage Summary

Measured from [jacoco.xml](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/target/site/jacoco/jacoco.xml) after running the 55 white-box tests (HTML report in `target/site/jacoco/index.html`, prior export in [3_Code_Coverage_Report.pdf](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/docs/3_Code_Coverage_Report.pdf)):

| Method | Instructions | Branches | Lines | Cyclomatic Complexity |
| :--- | :---: | :---: | :---: | :---: |
| `Account(String, double, String)` | `7 / 7` (100%) | — | `2 / 2` (100%) | `1 / 1` (V(G) = 1) |
| `Account(String, double, String, int)` | `15 / 15` (100%) | — | `6 / 6` (100%) | `1 / 1` (V(G) = 1) |
| `Account(double, String)` | `6 / 6` (100%) | — | `2 / 2` (100%) | `1 / 1` (V(G) = 1) |
| `Account.deposit(double)` | `19 / 19` (100%) | `4 / 4` (100%) | `4 / 4` (100%) | `3 / 3` (V(G) = 3) |
| `Account.withdraw(double)` | `31 / 31` (100%) | `8 / 8` (100%) | `6 / 6` (100%) | `5 / 5` (V(G) = 5) |
| `Account.transfer(Account, double, double)` | `48 / 48` (100%) | `14 / 14` (100%) | `9 / 9` (100%) | `8 / 8` (V(G) = 8) |
| `Account.updateStatus(String)` | `40 / 40` (100%) | `11 / 11` (100%) | `7 / 7` (100%) | `8 / 8` (V(G) = 8) |
| `Account.getBalance()` | `3 / 3` (100%) | — | `1 / 1` (100%) | `1 / 1` (V(G) = 1) |
| `Account.getStatus()` | `3 / 3` (100%) | — | `1 / 1` (100%) | `1 / 1` (V(G) = 1) |
| `Account.setStatus(String)` | `4 / 4` (100%) | — | `2 / 2` (100%) | `1 / 1` (V(G) = 1) |
| `Account.getAccountNumber()` | `3 / 3` (100%) | — | `1 / 1` (100%) | `1 / 1` (V(G) = 1) |
| `Account.getCreditScore()` *(not exercised by Section B)* | `0 / 3` (0%) | — | `0 / 1` (0%) | `0 / 1` (V(G) = 1) |
| **`com.bank.Account` Class Total (11 / 12 Methods)** | **`179 / 182` (98.4%)** | **`37 / 37` (100%)** | **`42 / 43` (97.7%)** | **`31 / 32` (96.9%)** |
| `TransactionProcessor.validateTransactionMetrics(...)` | `33 / 33` (100%) | `12 / 12` (100%) | `9 / 9` (100%) | `7 / 7` (V(G) = 7) |
| **Combined Total (All Tested Methods)** | **`212 / 212` (100%)** | **`49 / 49` (100%)** | **`51 / 51` (100%)** | **`38 / 38` (100%)** |

> Note: `Account.getCreditScore()` was added for the TDD/credit-score integration work and is covered outside Section B. Every method targeted by `AccountWhiteBoxTest` and `TransactionProcessorTest` achieves **100% instruction, branch, line, and cyclomatic complexity coverage**.
