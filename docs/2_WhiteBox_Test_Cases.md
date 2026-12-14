# White-Box Test Cases & Coverage Summary (Section B — Member 2)

- **Role:** Member 2 — White-Box Testing & Code Coverage
- **Framework & Tools:** JUnit 5 (`5.10.2`), JaCoCo Maven Plugin (`0.8.12`), Java 17
- **Target Classes:**
  - [Account.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/Account.java) (`deposit`, `withdraw`)
  - [TransactionProcessor.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/TransactionProcessor.java) (`validateTransactionMetrics`)
- **Test Suites:**
  - [AccountWhiteBoxTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/AccountWhiteBoxTest.java)
  - [TransactionProcessorTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/TransactionProcessorTest.java)
- **Execution Command:** `mvn -f SW-Testing\pom.xml test "-Dtest=AccountWhiteBoxTest,TransactionProcessorTest"`
- **Execution Result:** **20 / 20 Tests Passed** (`Failures: 0, Errors: 0, Skipped: 0`) — **100% Branch Coverage** on all target methods.

---

## 1. `AccountWhiteBoxTest` (`Account.deposit` & `Account.withdraw`)

| Test ID | Test Method | Target Method | CFG Path / Branch Covered | Preconditions & Inputs | Expected Output | Actual Output | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **WB01** | `testDeposit_ClosedAccount_ReturnsFalse` | `Account.deposit` | **P1:** `N1->N2(T)->N4->N7` (`Closed == true`, short-circuit) | Balance `100.0`, Status `"Closed"`, `deposit(50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB02** | `testDeposit_NegativeAmount_ReturnsFalse` | `Account.deposit` | **P2:** `N1->N2(F)->N3(T)->N4->N7` (`Closed == false`, `amount <= 0` negative) | Balance `100.0`, Status `"Verified"`, `deposit(-50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB03** | `testDeposit_ZeroAmount_ReturnsFalse` | `Account.deposit` | **P2:** `N1->N2(F)->N3(T)->N4->N7` (`Closed == false`, `amount <= 0` zero boundary) | Balance `100.0`, Status `"Verified"`, `deposit(0.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB04** | `testDeposit_VerifiedPositiveAmount_ReturnsTrue` | `Account.deposit` | **P3:** `N1->N2(F)->N3(F)->N5->N6->N7` (`Closed == false`, `amount > 0`) | Balance `100.0`, Status `"Verified"`, `deposit(50.0)` | Returns `true`, Balance `150.0` | `true`, Balance `150.0` | **PASS** |
| **WB05** | `testDeposit_SuspendedPositiveAmount_ReturnsTrue` | `Account.deposit` | **P3:** `N1->N2(F)->N3(F)->N5->N6->N7` (`Suspended != Closed`, `amount > 0`) | Balance `100.0`, Status `"Suspended"`, `deposit(25.0)` | Returns `true`, Balance `125.0` | `true`, Balance `125.0` | **PASS** |
| **WB06** | `testWithdraw_ClosedAccount_ReturnsFalse` | `Account.withdraw` | **P1:** `N1->N2(T)->N5->N8` (`Closed == true`, short-circuit) | Balance `100.0`, Status `"Closed"`, `withdraw(50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB07** | `testWithdraw_SuspendedAccount_ReturnsFalse` | `Account.withdraw` | **P2:** `N1->N2(F)->N3(T)->N5->N8` (`Closed == false`, `Suspended == true`) | Balance `100.0`, Status `"Suspended"`, `withdraw(50.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB08** | `testWithdraw_OverdraftAmount_ReturnsFalse` | `Account.withdraw` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N5->N8` (`amount > balance == true`) | Balance `100.0`, Status `"Verified"`, `withdraw(150.0)` | Returns `false`, Balance `100.0` | `false`, Balance `100.0` | **PASS** |
| **WB09** | `testWithdraw_VerifiedValidAmount_ReturnsTrue` | `Account.withdraw` | **P4:** `N1->N2(F)->N3(F)->N4(F)->N6->N7->N8` (`amount < balance`) | Balance `100.0`, Status `"Verified"`, `withdraw(40.0)` | Returns `true`, Balance `60.0` | `true`, Balance `60.0` | **PASS** |
| **WB10** | `testWithdraw_ExactBalanceBoundary_ReturnsTrue` | `Account.withdraw` | **P4:** `N1->N2(F)->N3(F)->N4(F)->N6->N7->N8` (`amount == balance` boundary) | Balance `100.0`, Status `"Verified"`, `withdraw(100.0)` | Returns `true`, Balance `0.0` | `true`, Balance `0.0` | **PASS** |

---

## 2. `TransactionProcessorTest` (`TransactionProcessor.validateTransactionMetrics`)

| Test ID | Test Method | CFG Path / Branch Covered | Inputs (`amount, balance, status, creditScore`) | Expected Output | Actual Output | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **WB11** | `testValidate_ClosedAccount_ReturnsFalse` | **P1:** `N1->N2(T)->N8->N10` (`Closed == true`, Line 7) | `(50.0, 1000.0, "Closed", 750)` | `false` | `false` | **PASS** |
| **WB12** | `testValidate_NegativeAmount_ReturnsFalse` | **P2:** `N1->N2(F)->N3(T)->N8->N10` (`amount <= 0` negative, Line 10) | `(-50.0, 1000.0, "Verified", 750)` | `false` | `false` | **PASS** |
| **WB13** | `testValidate_ZeroAmount_ReturnsFalse` | **P2:** `N1->N2(F)->N3(T)->N8->N10` (`amount <= 0` zero boundary, Line 10) | `(0.0, 1000.0, "Verified", 750)` | `false` | `false` | **PASS** |
| **WB14** | `testValidate_SuspendedAndAmountOver100_ReturnsFalse` | **P3:** `N1->N2(F)->N3(F)->N4(T)->N5(T)->N8->N10` (`Suspended && amount > 100.0`, Line 13) | `(150.0, 1000.0, "Suspended", 750)` | `false` | `false` | **PASS** |
| **WB15** | `testValidate_SuspendedAndAmountAt100Boundary_HighCredit_ReturnsTrue` | **P7:** `N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(F)->N9->N10` (`amount == 100.0` boundary, Lines 13 & 16) | `(100.0, 1000.0, "Suspended", 700)` | `true` | `true` | **PASS** |
| **WB16** | `testValidate_SuspendedAndAmountUnder100_LowCredit_ReturnsTrue` | `N1->N2(F)->N3(F)->N4(T)->N5(F)->N6(T)->N7(F)->N9->N10` (`Suspended`, `amount <= 100`, `creditScore < 600`, `amount <= 500`) | `(50.0, 1000.0, "Suspended", 500)` | `true` | `true` | **PASS** |
| **WB17** | `testValidate_LowCreditAndAmountOver500_ReturnsFalse` | **P4:** `N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(T)->N8->N10` (`creditScore < 600 && amount > 500.0`, Line 16) | `(600.0, 1000.0, "Verified", 550)` | `false` | `false` | **PASS** |
| **WB18** | `testValidate_LowCreditAndAmountAt500Boundary_ReturnsTrue` | **P6:** `N1->N2(F)->N3(F)->N4(F)->N6(T)->N7(F)->N9->N10` (`creditScore < 600`, `amount == 500.0` boundary, Line 16) | `(500.0, 1000.0, "Verified", 599)` | `true` | `true` | **PASS** |
| **WB19** | `testValidate_VerifiedAndCreditScoreAt600BoundaryHighAmount_ReturnsTrue` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10` (`creditScore == 600` boundary, Line 16) | `(1000.0, 2000.0, "Verified", 600)` | `true` | `true` | **PASS** |
| **WB20** | `testValidate_VerifiedHighCreditStandardAmount_ReturnsTrue` | **P5:** `N1->N2(F)->N3(F)->N4(F)->N6(F)->N9->N10` (standard `Verified`, Lines 13 & 16 false) | `(250.0, 1000.0, "Verified", 750)` | `true` | `true` | **PASS** |

---

## 3. JaCoCo Coverage Summary (Target Methods)

Measured from [jacoco.xml](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/target/site/jacoco/jacoco.xml) (full report exported to [3_Code_Coverage_Report.pdf](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/docs/3_Code_Coverage_Report.pdf)):

| Method | Instructions | Branches | Lines | Cyclomatic Complexity |
| :--- | :---: | :---: | :---: | :---: |
| `Account.deposit(double)` | `19 / 19` (**100%**) | `4 / 4` (**100%**) | `4 / 4` (**100%**) | `3 / 3` ($V(G) = 3$) |
| `Account.withdraw(double)` | `25 / 25` (**100%**) | `6 / 6` (**100%**) | `4 / 4` (**100%**) | `4 / 4` ($V(G) = 4$) |
| `TransactionProcessor.validateTransactionMetrics(...)` | `33 / 33` (**100%**) | `12 / 12` (**100%**) | `9 / 9` (**100%**) | `7 / 7` ($V(G) = 7$) |
| **Total (White-Box Targets)** | **`77 / 77` (100%)** | **`22 / 22` (100%)** | **`17 / 17` (100%)** | **`14 / 14` (100%)** |
