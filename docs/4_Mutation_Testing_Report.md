# Mutation Testing Report (Tasks 1–4 — Member 3)

- **Role:** Member 3 — Mutation Testing
- **Target Class:** [`Account.java`](../src/main/java/com/bank/Account.java) (`com.bank.Account`)
- **Tested Methods:** `deposit(double amount)`, `withdraw(double amount)`
- **Test Suite:** [`AccountMutationTestSuite.java`](../src/test/java/com/bank/mutation/AccountMutationTestSuite.java)
- **Framework:** JUnit 5 (`5.10.2`), Maven Surefire (`3.2.5`), Java 17 target
- **Execution Command:** `mvn -o test -Dtest=AccountMutationTestSuite -Djacoco.skip=true`
- **Baseline Result (Original `Account.java`):** **12 / 12 Tests Passed** (`Failures: 0, Errors: 0, Skipped: 0`)

> **Code Version Tested:** This suite targets the provided Java code package ([`Account.java`](../src/main/java/com/bank/Account.java) in the team repository, originally from `BankingSystemCodePackage.java`), where `withdraw(double amount)` includes the `amount <= 0` guard (`if (status.equals("Closed") || status.equals("Suspended") || amount <= 0)`). The abbreviated excerpt on Page 4 of the project PDF omits `amount <= 0` in `withdraw()`; tests `MT10` (`withdraw(0.0)`), `MT11` (`withdraw(-50.0)`), and mutant `M7` specifically exercise that guard in the provided code package and would not match the shorter PDF excerpt.

---

## Task 1 — Original JUnit Test Suite

`AccountMutationTestSuite` contains 12 unit tests (`MT01`–`MT12`) covering valid operations, zero and negative amount boundaries, overdraft attempts, `Suspended` and `Closed` account restrictions, exact-balance withdrawal, and sequential transactions. Every test verifies both the boolean return value and the resulting account balance via `assertEquals(..., account.getBalance(), 0.0001)`.

| Test ID | Test Method | Preconditions | Inputs | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **MT01** | `testValidDeposit_VerifiedAccount` | `ACC-1001`, Balance `100.0`, Status `"Verified"` | `deposit(50.0)` | Returns `true`, Balance `150.0` | Returns `true`, Balance `150.0` | **PASS** |
| **MT02** | `testValidWithdrawal_VerifiedAccount` | `ACC-1002`, Balance `100.0`, Status `"Verified"` | `withdraw(40.0)` | Returns `true`, Balance `60.0` | Returns `true`, Balance `60.0` | **PASS** |
| **MT03** | `testZeroDeposit_VerifiedAccount` | `ACC-1003`, Balance `100.0`, Status `"Verified"` | `deposit(0.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT04** | `testNegativeDeposit_VerifiedAccount` | `ACC-1004`, Balance `100.0`, Status `"Verified"` | `deposit(-50.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT05** | `testWithdrawalGreaterThanBalance_VerifiedAccount` | `ACC-1005`, Balance `100.0`, Status `"Verified"` | `withdraw(150.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT06** | `testWithdrawal_SuspendedAccount` | `ACC-1006`, Balance `100.0`, Status `"Suspended"` | `withdraw(50.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT07** | `testDeposit_ClosedAccount` | `ACC-1007`, Balance `100.0`, Status `"Closed"` | `deposit(50.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT08** | `testWithdrawal_ClosedAccount` | `ACC-1008`, Balance `100.0`, Status `"Closed"` | `withdraw(50.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT09** | `testWithdrawalEqualToBalance_VerifiedAccount` | `ACC-1009`, Balance `100.0`, Status `"Verified"` | `withdraw(100.0)` | Returns `true`, Balance `0.0` | Returns `true`, Balance `0.0` | **PASS** |
| **MT10** | `testZeroWithdrawal_VerifiedAccount` | `ACC-1010`, Balance `100.0`, Status `"Verified"` | `withdraw(0.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT11** | `testNegativeWithdrawal_VerifiedAccount` | `ACC-1011`, Balance `100.0`, Status `"Verified"` | `withdraw(-50.0)` | Returns `false`, Balance `100.0` | Returns `false`, Balance `100.0` | **PASS** |
| **MT12** | `testSequentialOperations_BalanceVerifiedAfterEachStep` | `ACC-1012`, Balance `200.0`, Status `"Verified"` | `deposit(100.0)`, `withdraw(120.0)`, `withdraw(200.0)` | `true` (`300.0`), `true` (`180.0`), `false` (`180.0`) | `true` (`300.0`), `true` (`180.0`), `false` (`180.0`) | **PASS** |

---

## Task 2 — Created Mutants (`M1`–`M10`)

Each mutant is stored in its own folder under `mutants/` as a standalone copy of `Account.java` with **exactly one small change** applied (plus a one-line comment identifying the mutant).

- **Baseline Mutants (`M1`–`M6`):** Implement the six mutation targets suggested in the project specification.
- **Extended Mutants (`M7`–`M10`):** Add four additional mutations because the specification states that `M1`–`M6` are suggestions rather than the complete answer. These cover the withdrawal zero-amount boundary (`M7`), the withdrawal `Closed`-status guard (`M8`), logical operator replacement `||` → `&&` in `deposit()` (`M9`), and an equivalent Absolute Value Insertion (`ABS`) mutant (`M10`).

### Summary Table

| Mutant ID | File | Target Method | Operator / Category |
| :--- | :--- | :--- | :--- |
| **M1** | [`M1_DepositBoundary/Account.java`](../mutants/M1_DepositBoundary/Account.java) | `deposit()` | Relational operator replacement (boundary) |
| **M2** | [`M2_DepositStatus/Account.java`](../mutants/M2_DepositStatus/Account.java) | `deposit()` | Guard removal (`Closed` check) |
| **M3** | [`M3_DepositCalc/Account.java`](../mutants/M3_DepositCalc/Account.java) | `deposit()` | Arithmetic assignment mutation (`+=` → `-=`) |
| **M4** | [`M4_WithdrawBoundary/Account.java`](../mutants/M4_WithdrawBoundary/Account.java) | `withdraw()` | Relational operator replacement (boundary) |
| **M5** | [`M5_WithdrawStatus/Account.java`](../mutants/M5_WithdrawStatus/Account.java) | `withdraw()` | Guard removal (`Suspended` check) |
| **M6** | [`M6_WithdrawCalc/Account.java`](../mutants/M6_WithdrawCalc/Account.java) | `withdraw()` | Arithmetic assignment mutation (`-=` → `+=`) |
| **M7** | [`M7_WithdrawAmountBoundary/Account.java`](../mutants/M7_WithdrawAmountBoundary/Account.java) | `withdraw()` | Relational operator replacement (boundary) |
| **M8** | [`M8_WithdrawClosedStatus/Account.java`](../mutants/M8_WithdrawClosedStatus/Account.java) | `withdraw()` | Guard removal (`Closed` check) |
| **M9** | [`M9_DepositLogicalOperator/Account.java`](../mutants/M9_DepositLogicalOperator/Account.java) | `deposit()` | Conditional operator replacement (`\|\|` → `&&`) |
| **M10** | [`M10_DepositEquivalentAbs/Account.java`](../mutants/M10_DepositEquivalentAbs/Account.java) | `deposit()` | Absolute value insertion (`ABS`, equivalent) |

### Detailed Mutant Specifications

#### M1 — Deposit Boundary (`M1_DepositBoundary`)
1. **Original statement:** `if (status.equals("Closed") || amount <= 0) {`
2. **Mutated statement:** `if (status.equals("Closed") || amount < 0) {`
3. **Defect represented:** Off-by-one boundary error that mistakenly permits zero-value deposits instead of rejecting non-positive amounts.
4. **Detecting test input:** `deposit(0.0)` on a `"Verified"` account with balance `100.0` (`MT03`).

#### M2 — Deposit Status Check (`M2_DepositStatus`)
1. **Original statement:** `if (status.equals("Closed") || amount <= 0) {`
2. **Mutated statement:** `if (amount <= 0) {`
3. **Defect represented:** Missing account-status authorization check allowing funds to be deposited into a `"Closed"` account.
4. **Detecting test input:** `deposit(50.0)` on a `"Closed"` account with balance `100.0` (`MT07`).

#### M3 — Deposit Calculation (`M3_DepositCalc`)
1. **Original statement:** `balance += amount;`
2. **Mutated statement:** `balance -= amount;`
3. **Defect represented:** Inverted arithmetic sign that subtracts deposited funds from the account balance instead of adding them.
4. **Detecting test input:** `deposit(50.0)` on a `"Verified"` account with balance `100.0` (`MT01`), or `deposit(100.0)` on balance `200.0` (`MT12`).

#### M4 — Withdrawal Boundary (`M4_WithdrawBoundary`)
1. **Original statement:** `if (amount > balance) {`
2. **Mutated statement:** `if (amount >= balance) {`
3. **Defect represented:** Off-by-one overdraft check that wrongly rejects withdrawing the exact remaining balance.
4. **Detecting test input:** `withdraw(100.0)` on a `"Verified"` account with balance `100.0` (`MT09`).

#### M5 — Withdrawal Status Check (`M5_WithdrawStatus`)
1. **Original statement:** `if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) {`
2. **Mutated statement:** `if (status.equals("Closed") || amount <= 0) {`
3. **Defect represented:** Missing status restriction allowing withdrawals from a `"Suspended"` account.
4. **Detecting test input:** `withdraw(50.0)` on a `"Suspended"` account with balance `100.0` (`MT06`).

#### M6 — Withdrawal Calculation (`M6_WithdrawCalc`)
1. **Original statement:** `balance -= amount;`
2. **Mutated statement:** `balance += amount;`
3. **Defect represented:** Inverted arithmetic sign that credits the account instead of debiting it during a withdrawal.
4. **Detecting test input:** `withdraw(40.0)` on a `"Verified"` account with balance `100.0` (`MT02`), `withdraw(100.0)` (`MT09`), or `withdraw(120.0)` (`MT12`).

#### M7 — Withdrawal Amount Boundary (`M7_WithdrawAmountBoundary`)
1. **Original statement:** `if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) {`
2. **Mutated statement:** `if (status.equals("Closed") || status.equals("Suspended") || amount < 0) {`
3. **Defect represented:** Off-by-one boundary error that mistakenly accepts zero-value withdrawals.
4. **Detecting test input:** `withdraw(0.0)` on a `"Verified"` account with balance `100.0` (`MT10`).

#### M8 — Withdrawal Closed-Status Check (`M8_WithdrawClosedStatus`)
1. **Original statement:** `if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) {`
2. **Mutated statement:** `if (status.equals("Suspended") || amount <= 0) {`
3. **Defect represented:** Missing status restriction allowing withdrawals from a `"Closed"` account.
4. **Detecting test input:** `withdraw(50.0)` on a `"Closed"` account with balance `100.0` (`MT08`).

#### M9 — Deposit Logical Operator (`M9_DepositLogicalOperator`)
1. **Original statement:** `if (status.equals("Closed") || amount <= 0) {`
2. **Mutated statement:** `if (status.equals("Closed") && amount <= 0) {`
3. **Defect represented:** Incorrect boolean logic requiring *both* a closed account *and* a non-positive amount to reject a deposit, allowing invalid amounts on open accounts and positive deposits on closed accounts.
4. **Detecting test input:** `deposit(0.0)` on `"Verified"` (`MT03`), `deposit(-50.0)` on `"Verified"` (`MT04`), or `deposit(50.0)` on `"Closed"` (`MT07`).

#### M10 — Deposit Absolute Value Insertion (`M10_DepositEquivalentAbs`)
1. **Original statement:** `balance += amount;`
2. **Mutated statement:** `balance += Math.abs(amount);`
3. **Defect represented:** Theoretical fault from inserting `Math.abs()` on the deposit amount; produces no behavioral change due to the preceding guard `amount <= 0`.
4. **Detecting test input:** None exists — mutant is semantically equivalent to the original code (see justification under Task 3).

---

## Task 3 — Mutant Execution & Classification

Each mutant was swapped into `src/main/java/com/bank/Account.java` one at a time, `target/classes/com/bank/Account.class` was deleted and recompiled cleanly from the mutated source, and `AccountMutationTestSuite` (12 tests) was executed via Maven Surefire. After all 10 runs, the original `Account.java` was restored and re-verified (`12 / 12` passed).

| Mutant | Test Input | Original Result | Mutant Result | Detected By (Failures) | Outcome |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **M1** | `Verified`, `bal=100.0`, `deposit(0.0)` | `false`, `bal=100.0` | `true`, `bal=100.0` | `MT03` (`1 / 12` failed) | **Killed** |
| **M2** | `Closed`, `bal=100.0`, `deposit(50.0)` | `false`, `bal=100.0` | `true`, `bal=150.0` | `MT07` (`1 / 12` failed) | **Killed** |
| **M3** | `Verified`, `bal=100.0`, `deposit(50.0)`; `bal=200.0`, `deposit(100.0)` | `true`, `bal=150.0`; `true`, `bal=300.0` | `true`, `bal=50.0`; `true`, `bal=100.0` | `MT01`, `MT12` (`2 / 12` failed) | **Killed** |
| **M4** | `Verified`, `bal=100.0`, `withdraw(100.0)` | `true`, `bal=0.0` | `false`, `bal=100.0` | `MT09` (`1 / 12` failed) | **Killed** |
| **M5** | `Suspended`, `bal=100.0`, `withdraw(50.0)` | `false`, `bal=100.0` | `true`, `bal=50.0` | `MT06` (`1 / 12` failed) | **Killed** |
| **M6** | `Verified`, `bal=100.0`, `withdraw(40.0)`; `withdraw(100.0)`; `bal=300.0`, `withdraw(120.0)` | `true`, `bal=60.0`; `0.0`; `180.0` | `true`, `bal=140.0`; `200.0`; `420.0` | `MT02`, `MT09`, `MT12` (`3 / 12` failed) | **Killed** |
| **M7** | `Verified`, `bal=100.0`, `withdraw(0.0)` | `false`, `bal=100.0` | `true`, `bal=100.0` | `MT10` (`1 / 12` failed) | **Killed** |
| **M8** | `Closed`, `bal=100.0`, `withdraw(50.0)` | `false`, `bal=100.0` | `true`, `bal=50.0` | `MT08` (`1 / 12` failed) | **Killed** |
| **M9** | `Verified`, `deposit(0.0)` / `deposit(-50.0)`; `Closed`, `deposit(50.0)` | All `false`, `bal=100.0` | `deposit(0.0)`: `true`, `bal=100.0`; `deposit(-50.0)`: `true`, `bal=50.0`; `Closed` `deposit(50.0)`: `true`, `bal=150.0` | `MT03`, `MT04`, `MT07` (`3 / 12` failed) | **Killed** |
| **M10** | All 12 test cases (`MT01`–`MT12`) | `12 / 12` PASS | `12 / 12` PASS | None (`0 / 12` failed) | **Equivalent** |

*Note:* For mutants killed by a boolean assertion failure (`assertFalse` / `assertTrue`), JUnit stops execution at the first failing assertion in the test method; the balance values shown in **Mutant Result** reflect the actual state change produced by each mutant's code.

### Equivalent Mutant Justification (`M10`)

In `deposit(double amount)`, the balance update statement (`balance += amount;`) is only reachable if the preceding entry guard (`if (status.equals("Closed") || amount <= 0)`) evaluates to `false`:

```java
if (status.equals("Closed") || amount <= 0) {
    return false;
}
balance += amount; // M10: balance += Math.abs(amount);
```

For execution to reach the balance update statement, `amount <= 0` must be `false`. In IEEE-754 floating-point arithmetic, `amount <= 0` is `false` if and only if either:
1. **`amount > 0`** (including `+Infinity`), in which case `Math.abs(amount) == amount`; or
2. **`amount` is `NaN`**, in which case `Math.abs(NaN)` is `NaN`, so `balance + Math.abs(amount)` yields the exact same result (`NaN`) as `balance + amount`.

Therefore, for every possible `double` value (including `-0.0`, `+0.0`, negative numbers, positive numbers, infinities, and `NaN`) and every account status, `M10` produces the exact same return value and exact same updated `balance` as the original program. No test input can distinguish `M10` from the original, confirming it is a genuine **equivalent mutant**.

### Note on Surviving vs. Equivalent Mutants

A surviving mutant is not automatically equivalent. For example, if the test suite only checked zero-value deposits (`MT03`) as listed in the minimum prompt and omitted zero-value withdrawals, mutant **`M7`** (`withdraw` boundary `amount <= 0` → `amount < 0`) would have *survived* despite being non-equivalent. Including `MT10` (`withdraw(0.0)`) closed that test gap and killed `M7`.

---

## Task 4 — Mutation Score Calculation

Using the required formula:

$$\text{Mutation Score} = 100 \times \frac{\text{Killed Mutants}}{\text{Total Mutants} - \text{Equivalent Mutants}}$$

### Full Suite Result (`M1`–`M10`)

- **Total Mutants:** `10` (`M1`–`M10`)
- **Killed Mutants:** `9` (`M1`–`M9`)
- **Survived Mutants:** `0`
- **Equivalent Mutants:** `1` (`M10`)

$$\text{Mutation Score} = 100 \times \frac{9}{10 - 1} = 100 \times \frac{9}{9} = \mathbf{100.0\%}$$

### Baseline Mutants Subset (`M1`–`M6`)

For reference against the six suggested baseline mutations alone:

- **Total Baseline Mutants:** `6` (`M1`–`M6`)
- **Killed Mutants:** `6` (`M1`–`M6`)
- **Equivalent Mutants:** `0`

$$\text{Mutation Score (Baseline)} = 100 \times \frac{6}{6 - 0} = 100 \times \frac{6}{6} = \mathbf{100.0\%}$$

---

## Additional QA Findings & Assumptions (`Account.java`)

During mutation analysis of `Account.java`, the following defect and specification discrepancies were identified in the provided implementation (documented here without modifying the shared `Account.java` source file):

1. **Defect Found — `Double.NaN` Bypasses Validation and Corrupts Balance:**
   In IEEE-754 floating-point arithmetic, `Double.NaN <= 0` and `Double.NaN > balance` both evaluate to `false`. Consequently, `deposit(Double.NaN)` (on any non-`"Closed"` account) and `withdraw(Double.NaN)` (on a `"Verified"` account) pass all guards, return `true`, and permanently turn `balance` into `NaN`. Note that mutant **`M10`** remains strictly equivalent even for `NaN`, because `Math.abs(Double.NaN)` returns `NaN`, producing the exact same `true` return value and `NaN` balance as the original code.
2. **Assumption on `"Suspended"` Account Deposits:**
   Although the project handout describes `"Suspended"` as *"View only"* (while listing only `Withdraw` and `Transfer` as illegal actions), `Account.deposit()` only checks `status.equals("Closed")`, so positive deposits into a `"Suspended"` account return `true` and increase `balance`. Consistent with Task 1 requirements, `MT01`–`MT12` test the provided implementation as written and do not assert against `"Suspended"` deposits.
3. **Specification Gap on `"Unverified"` Accounts:**
   The lifecycle specification states that `"Unverified"` accounts allow *"No deposits or withdrawals permitted."* However, neither `deposit()` nor `withdraw()` in `Account.java` checks `status.equals("Unverified")`, meaning `"Unverified"` accounts are currently permitted to deposit and withdraw funds.
