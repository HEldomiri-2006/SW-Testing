# Code Explanation: `BankingIntegrationTest.java` (Manual Written Mocks + End-to-End)

**Source File:** `src/test/java/com/bank/integration/BankingIntegrationTest.java`  
**Role in the System:** Verifies the banking integration chain (**JUnit Driver → `ClientController` → `AccountService` → `Account`**) using **21 automated tests (`INT-01`–`INT-18`, `INT-21`–`INT-23`)** with **plain-Java manual written mocks** (zero Mockito framework):

- **Step 1 (`INT-01`–`INT-02`):** Real `AccountService` + `Account` storage & lookup foundation.
- **Step 2 (`INT-03`–`INT-06`):** Top-down contract tests using manual written mocks (`MockAccountService` & `MockAccount`).
- **Step 3 (`INT-07`–`INT-13`):** Real end-to-end single-account transactions.
- **Step 4 (`INT-14`–`INT-18`, `INT-21`–`INT-23`):** Real end-to-end multi-account transfers, lifecycle transitions, and bug-exposing tests against untouched original `Account.java`.

---

## How the Manual Written Mocks Work

Instead of using Mockito to generate fake classes at runtime, `BankingIntegrationTest.java` defines two lightweight subclasses directly in Java:

1. **`MockAccountService extends AccountService`**
   - **Stubbing fields:** `depositResult`, `withdrawalResult`, and `stubbedAccounts` (via `stubAccount(accNo, account)`) let each test control what `processDeposit`, `processWithdrawal`, and `findAccount` return.
   - **Mock verification fields:** `depositCallCount`, `lastDepositAccount`, `lastDepositAmount`, `withdrawalCallCount`, `lastWithdrawalAccount`, `lastWithdrawalAmount`, `findAccountCallCount`, and `requestedAccountNumbers` record every invocation so tests can assert exact call counts and arguments.

2. **`MockAccount extends Account`**
   - **Stubbing field:** `transferResult` controls what `transfer(...)` returns.
   - **Mock verification fields:** `transferCallCount`, `lastTransferTarget`, `lastTransferAmount`, and `lastTransferLimit` prove `ClientController.handleTransfer` passed the exact `$1000.0` daily transfer limit and target account.

---

## Why No ByteBuddy / Surefire `<argLine>` Workaround Is Needed
Because `BankingIntegrationTest.java` uses plain Java subclasses instead of Mockito's runtime ByteBuddy agent, `pom.xml` requires **no special JVM flags** (`-Dnet.bytebuddy.experimental=true`) and runs cleanly on Java 17 through Java 23+ with zero JVM agent warnings.
