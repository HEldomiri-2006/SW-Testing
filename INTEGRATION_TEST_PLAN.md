# Integration Test Plan — Banking Testing Project

**Project:** `banking-testing-project` (`com.bank`)  
**Repository Root:** `SW-Testing/`  
**Prepared By:** Senior Software Testing Engineer  
**Date:** December 25, 2026  

---

## 1. Project Overview & Module Connections

### 1.1 Tech Stack & Current Architecture
Based on the actual repository files (`pom.xml`, `src/main/`, and `src/test/`):

- **Language & Build Tool:** Java 17 (`maven.compiler.release=17` in `pom.xml`), built with **Apache Maven**.
- **Testing & Reporting Frameworks (in `pom.xml`):**
  - **JUnit 5** (`org.junit.jupiter:junit-jupiter:5.10.2`) — test runner and assertions (with plain-Java **manual written mocks** `MockAccountService` & `MockAccount` in `BankingIntegrationTest.java`).
  - **Selenium WebDriver** (`org.seleniumhq.selenium:selenium-java:4.19.1`) — drives a real headless Chrome or Edge browser for UI tests.
  - **Maven Surefire** (`3.2.5`) — executes JUnit 5 tests during `mvn test`.
  - **JaCoCo** (`0.8.12`) — measures code coverage and writes reports to `target/site/jacoco/`.
  - *(Note: `mockito-core` & `mockito-junit-jupiter` remain listed in `pom.xml` to stay identical with `origin/main`, though `BankingIntegrationTest.java` uses manual written mocks with zero Mockito dependency.)*
- **Database & External Services:** **None.**
  - The Java backend stores accounts in memory inside an `ArrayList<Account>` in `src/main/java/com/bank/AccountService.java`.
  - The HTML frontend (`src/main/resources/gui/admin.html` and `dashboard.html`) stores demo accounts in browser `localStorage` under the key `"bankingSystemAccounts"`.
  - There is **no HTTP server, REST API, SQL database, or external service** connecting the HTML files to the Java classes.
- **Production Modules (`src/main/`):**
  - `src/main/java/com/bank/ClientController.java` — entry point for deposit, withdrawal, and transfer actions; enforces `dailyTransferLimit = 1000.0` and returns user-facing status strings.
  - `src/main/java/com/bank/AccountService.java` — holds the in-memory `List<Account>`, looks up accounts by account number, and delegates deposits/withdrawals to `Account`.
  - `src/main/java/com/bank/Account.java` — holds `accountNumber`, `balance`, and `status` (`Unverified`, `Verified`, `Suspended`, `Closed`); enforces balance and status rules for `deposit`, `withdraw`, `transfer`, and `updateStatus`.
  - `src/main/java/com/bank/TransactionProcessor.java` — standalone static validator (`validateTransactionMetrics`), **not currently called** by any other class.
  - `src/main/java/com/bank/CreditScoreService.java` — standalone credit-score rule evaluator (`checkCreditScore`), **not currently called** by any other class.
  - `src/main/resources/gui/login.html`, `dashboard.html`, `admin.html` — standalone HTML/CSS/JS pages communicating via URL query parameters and browser `localStorage`.
- **Existing Test Suite (`src/test/java/com/bank/`):**
  - **Implemented:** `integration/BankingIntegrationTest.java` (21 tests: `INT-01`–`INT-18`, `INT-21`–`INT-23` — 16 passing + 5 defect-exposing failures against untouched `origin/main` `Account.java`), `ui/DashboardUITest.java` (12 Selenium tests passing, including `INT-19`–`INT-20`), `tdd/CreditScoreServiceTest.java` (8 TDD tests passing).
  - **Empty Skeletons (not implemented yet):** `blackbox/AccountBlackBoxTest.java`, `whitebox/AccountWhiteBoxTest.java`, `whitebox/TransactionProcessorTest.java`, `state/AccountStateTest.java`, `mutation/AccountMutationTestSuite.java`.

### 1.2 How the Modules Connect

```mermaid
flowchart TD
    subgraph Frontend["Static Browser UI (src/main/resources/gui/)"]
        Login["login.html (Validates ID, PIN, Role)"]
        Dashboard["dashboard.html (Client Actions & Button Locks)"]
        Admin["admin.html (State Transitions & Audit Log)"]
        LS["Browser localStorage ('bankingSystemAccounts')"]

        Login -->|"Client role (?account=ACC-XXXX)"| Dashboard
        Login -->|"Admin role (?admin=ACC-XXXX)"| Admin
        Admin -->|"Saves updated status"| LS
        LS -->|"Loads status on open"| Dashboard
        Admin -->|"View link (?account=ACC-XXXX)"| Dashboard
    end

    subgraph Backend["Java Backend (src/main/java/com/bank/)"]
        Controller["ClientController.java (handleDeposit, handleWithdrawal, handleTransfer)"]
        Service["AccountService.java (addAccount, findAccount, processDeposit, processWithdrawal)"]
        MemList["In-Memory ArrayList of Account"]
        Acc["Account.java (deposit, withdraw, transfer, updateStatus)"]

        Controller -->|"processDeposit / processWithdrawal"| Service
        Controller -->|"findAccount (source & target)"| Service
        Controller -->|"source.transfer(target, amount, 1000.0)"| Acc
        Service -->|"Stores & searches"| MemList
        Service -->|"deposit / withdraw"| Acc
    end

    subgraph Standalone["Currently Unconnected Java Modules"]
        TP["TransactionProcessor.java (validateTransactionMetrics)"]
        CS["CreditScoreService.java (checkCreditScore)"]
    end

    Frontend -. "No HTTP/API bridge in current code" .- Backend
```

---

## 2. Scope

### 2.1 In Scope (What Will Be Tested)
- **Java Layer-to-Layer Integration:**
  - `ClientController.java` ↔ `AccountService.java` ↔ `Account.java` for deposits, withdrawals, and transfers.
  - Message mapping: confirming `true`/`false` outcomes from `Account` and `AccountService` produce the exact response strings returned by `ClientController`.
  - Cross-account operations: transferring funds between two `Account` objects through `ClientController` and `AccountService` while enforcing `dailyTransferLimit = 1000.0`.
  - Lifecycle-to-transaction integration: calling `Account.updateStatus(...)` (`Verify`, `Violation`, `Appeal`, `AdminAction`) and verifying how `ClientController` and `AccountService` respond in each resulting state.
  - Missing-account, `null`, negative/zero, overdraft, and boundary-value handling across module boundaries.
- **Browser Cross-Page Integration:**
  - Role-based routing from `login.html` to `dashboard.html` (`?account=...`) and `admin.html` (`?admin=...`).
  - Live account-status synchronization from `admin.html` → `localStorage` (`"bankingSystemAccounts"`) → `dashboard.html` (verifying that suspending or closing an account in Admin locks buttons in Dashboard).

### 2.2 Out of Scope (What Will Not Be Tested Here)
- **Single-class unit / white-box / mutation tests** for isolated methods (covered by `blackbox/`, `whitebox/`, `mutation/`, `state/`, and `tdd/`).
- **Visual styling, typos, and single-page UI layout checks** (covered by Section C UI Testing and `docs/4_UI_Bug_List.md`).
- **Database, REST API, or network integration** (no database or web server exists in the codebase).
- **Wiring `TransactionProcessor` or `CreditScoreService` into `ClientController`** (neither class is connected to the controller in the current code; see Open Questions).
- **Performance, concurrency/thread-safety, and security penetration testing** (not part of the current project requirements).

---

## 3. Integration Points Ranked by Risk

*An **integration point** is a boundary where one module calls or shares data with another. Bugs here are expensive because each module may look fine alone while failing when combined.*

| Rank | Integration Point (File Paths & Methods) | Risk Level | Why It Is High Risk |
| :---: | :--- | :---: | :--- |
| **1** | `ClientController.handleTransfer` → `AccountService.findAccount` → `Account.transfer` → `Account.deposit` | **Critical** | Moves real money across **two** accounts. Original `Account.java` (`origin/main`) fails to block self-transfers (`targetAccount == this`), transfers into a `Suspended` target, transfers involving `Unverified` accounts, and `NaN`/infinite amounts (exposed by `INT-13`, `INT-17`, `INT-22`, `INT-23`). Also, `ClientController` calls `source.transfer(...)` directly instead of going through `AccountService`. |
| **2** | `ClientController.handleWithdrawal` → `AccountService.processWithdrawal` → `Account.withdraw` | **Critical** | Directly reduces account balance. Original `Account.java` enforces overdraft, `<= 0`, `Suspended`, and `Closed`, but fails to block `Unverified` accounts and `NaN`/infinite amounts (exposed by `INT-13` & `INT-23`). |
| **3** | `ClientController.handleDeposit` → `AccountService.processDeposit` → `Account.deposit` | **High** | Directly increases account balance. Original `Account.java` only blocks `Closed` and `<= 0`, wrongly allowing deposits on `Suspended` and `Unverified` accounts and accepting `NaN`/`Infinity` (exposed by `INT-13`, `INT-21`, `INT-23`). |
| **4** | `Account.updateStatus` ↔ `ClientController` / `AccountService` transactions | **High** | State transitions (`Unverified → Verified → Suspended → Closed`, plus `Appeal`) control which transactions succeed. An illegal transition (e.g., reopening a `Closed` account) would let blocked accounts transact again. |
| **5** | `AccountService.addAccount` & `findAccount` ↔ `List<Account>` in-memory store | **High** | `addAccount(null)` or an `Account` with a `null` `accountNumber` causes a `NullPointerException` inside `findAccount`. Duplicate account numbers are allowed and silently shadow later entries because `findAccount` returns the first match. |
| **6** | `admin.html` ↔ `localStorage ("bankingSystemAccounts")` ↔ `dashboard.html` | **Medium** | Shared browser state controls live lockout. If the JSON schema or key name drifts between pages, suspending an account in Admin will not disable buttons in Dashboard. Also, `dashboard.html` currently does **not** write updated balances back to `localStorage`, and URL query params override `localStorage`. |
| **7** | `login.html` → `dashboard.html` / `admin.html` URL routing | **Low** | Passes `?account=ACC-XXXX` or `?admin=ACC-XXXX` via query string. Low financial risk, but broken URL encoding or routing breaks entry into both operational pages. |

---

## 4. Recommended Approach & Why

### Brief Explanation of the Three Classic Approaches
- **Top-Down Integration:** Start testing from the top-level module (`ClientController`) and replace lower modules (`AccountService`, `Account`) with **stubs/mocks** (fake objects that return preset answers). Gradually replace fakes with real modules.
- **Bottom-Up Integration:** Start from the lowest module (`Account`), combine it with the layer above (`AccountService`), and use a **driver** (a test script that calls the module) until reaching the top (`ClientController`).
- **Sandwich (Hybrid) Integration:** Combine both — test the top layer downward with mocks/stubs **and** build upward from the bottom with real modules, meeting in the middle (`AccountService`).

### Recommendation: **Sandwich (Hybrid) Integration**
For this specific codebase, **Sandwich Integration** is the best fit:

1. **Top-Down Layer (`ClientController` with Manual Written Mocks `MockAccountService` & `MockAccount`):**
   - Verifies that `ClientController.java` calls the exact right methods on `AccountService` and `Account`, passes `dailyTransferLimit = 1000.0`, checks for `null` accounts, and translates `true`/`false` into the exact user-facing strings — independent of `AccountService`'s internal `ArrayList`, with zero runtime mocking framework overhead.
2. **Bottom-Up / Real-Object Integration (`Account` → `AccountService` → `ClientController`):**
   - Because there is **no database or network**, running all three real Java classes together takes only milliseconds. Testing real objects catches genuine multi-class bugs that mocks hide (such as `NullPointerException` on missing/null data, balance math errors, transfer limit edge cases, and `"Unverified"` status behavior).
3. **Browser Cross-Page Integration (`login.html` → `admin.html` ↔ `dashboard.html`):**
   - Tested as real HTML pages in headless Chrome/Edge via Selenium because `localStorage` and URL navigation only work meaningfully inside a real browser engine.

---

## 5. Step-by-Step Test Order

Execute integration tests in this exact sequence so failures are easy to pinpoint:

1. **Step 1 — Storage & Lookup Foundation (`AccountService` + `Account`):**
   - Verify adding accounts, looking up existing vs. missing account numbers, and handling edge cases (`null`, duplicates).
2. **Step 2 — Top-Down Controller Contract (`ClientController` + Manual Mocks `MockAccountService` / `MockAccount`):**
   - Use manual written mocks (`MockAccountService` & `MockAccount`) to verify that `handleDeposit`, `handleWithdrawal`, and `handleTransfer` delegate with the exact expected parameters (including `$1000.0`) and return the exact expected messages for success, failure, and missing accounts.
3. **Step 3 — Real End-to-End Single-Account Transactions (`ClientController` → `AccountService` → `Account`):**
   - Run real deposit and withdrawal flows covering valid amounts, zero/negative amounts, overdrafts, missing accounts, `Suspended`, `Closed`, and `Unverified` states.
4. **Step 4 — Real End-to-End Multi-Account Transfers & Lifecycle Transitions:**
   - Test valid transfers, transfers to `Closed` or missing accounts, exact `$1000.00` vs. `$1000.01` boundary, self-transfers, and full status transitions (`Unverified → Verified → Suspended → Verified → Closed`).
5. **Step 5 — Frontend Cross-Page Integration (`login.html`, `admin.html`, `dashboard.html`):**
   - Verify role-based redirect from `login.html`, then verify that state changes performed in `admin.html` persist to `localStorage` and immediately lock/unlock buttons in `dashboard.html`.

---

## 6. Integration Test Cases

*Priority scale: **P0** = Blocker / Financial Integrity, **P1** = High / Core Flow, **P2** = Medium / Edge Case.*  
*Test IDs are numbered sequentially (`INT-01` to `INT-23`). Against the untouched original `Account.java` from `origin/main`, 16 Java integration tests pass and 5 (`INT-13`, `INT-17`, `INT-21`, `INT-22`, `INT-23`) intentionally fail to expose real bugs in the System Under Test.*

| ID | Step / Group | Modules Involved | Scenario | Test Data | Steps | Expected Result | Priority |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **INT-01** | Step 1: Storage & Lookup | `AccountService`, `Account` | Register and look up existing vs. missing accounts | `ACC-1001` (`1000.0`, `Verified`); missing `ACC-9999` | Add `ACC-1001`; call `findAccount("ACC-1001")` and `findAccount("ACC-9999")` | Returns matching `Account` for `ACC-1001`; returns `null` for `ACC-9999` | **P0** |
| **INT-02** | Step 1: Storage & Lookup | `AccountService`, `Account` | Edge case: `null` lookup & duplicate account IDs | `findAccount(null)`; duplicate `ACC-1001` (`2500.0`, `Suspended`) | Call `findAccount(null)`; add duplicate `ACC-1001` and call `findAccount("ACC-1001")` | `findAccount(null)` returns `null` safely; duplicate lookup returns first registered match (`1000.0`, `Verified`) | **P2** |
| **INT-03** | Step 2: Top-Down Manual Mocks | `ClientController`, `MockAccountService` | Manual mock deposit success & failure delegation | `accNo="ACC-1001"`, `amount=250.0` (`true`), `amount=-50.0` (`false`) | Set `depositResult = true`, then `false`; call `handleDeposit` and assert call count & recorded arguments | Returns `"Deposit successful"`, then `"Deposit failed: Invalid amount or account closed"`; `depositCallCount == 2` | **P0** |
| **INT-04** | Step 2: Top-Down Manual Mocks | `ClientController`, `MockAccountService` | Manual mock withdrawal success & failure mapping | `accNo="ACC-1001"`, `amount=100.0` | Set `withdrawalResult = true`, then `false`; call `handleWithdrawal` and assert call count & arguments | Returns `"Withdrawal successful"`, then `"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"`; `withdrawalCallCount == 2` | **P0** |
| **INT-05** | Step 2: Top-Down Manual Mocks | `ClientController`, `MockAccountService` | Manual mock transfer with missing target account | `source="ACC-1001"` (real), `target="ACC-9999"` (unstubbed → `null`), `amount=100.0` | Call `stubAccount("ACC-1001", source)`; call `handleTransfer` and assert `findAccountCallCount == 2` & `requestedAccountNumbers` | Returns `"Transfer failed: Account not found"`; source balance unchanged | **P0** |
| **INT-06** | Step 2: Top-Down Manual Mocks | `ClientController`, `MockAccountService`, `MockAccount` | Manual mock transfer passes exact `$1000.0` limit | `amount=200.0` (pass), `amount=1500.0` (fail), `limit=1000.0` | Stub `MockAccount` & `target` in `MockAccountService`; toggle `mockSource.transferResult` (`true` then `false`) | Maps to `"Transfer successful"` and failure message; asserts `lastTransferLimit == 1000.0` and `transferCallCount == 2` | **P0** |
| **INT-07** | Step 3: E2E Single-Account | `ClientController`, `AccountService`, `Account` | End-to-end valid deposit on `Verified` account | `ACC-1001` (`balance=1000.0`, `Verified`), `amount=200.0` | Register account in `AccountService`; call `handleDeposit("ACC-1001", 200.0)` | Returns `"Deposit successful"`; `findAccount("ACC-1001").getBalance() == 1200.0` | **P0** |
| **INT-08** | Step 3: E2E Single-Account | `ClientController`, `AccountService`, `Account` | End-to-end zero & negative deposit failure | `ACC-1001` (`balance=1000.0`, `Verified`), `amounts = 0.0, -50.0` | Call `handleDeposit` with `0.0`, then `-50.0` | Both return `"Deposit failed: Invalid amount or account closed"`; balance remains `1000.0` | **P1** |
| **INT-09** | Step 3: E2E Single-Account | `ClientController`, `AccountService`, `Account` | End-to-end deposit & withdrawal on non-existent account | `accNo="ACC-9999"`, `amount=100.0` | Call `handleDeposit("ACC-9999", 100.0)` and `handleWithdrawal("ACC-9999", 100.0)` | Both return failure messages safely; no exception | **P1** |
| **INT-10** | Step 3: E2E Single-Account | `ClientController`, `AccountService`, `Account` | End-to-end valid withdrawal & exact-balance withdrawal | `ACC-1001` (`balance=1000.0`, `Verified`), `amounts = 50.0`, then `950.0` | Call `handleWithdrawal("ACC-1001", 50.0)`, then `handleWithdrawal("ACC-1001", 950.0)` | Both return `"Withdrawal successful"`; balance goes `950.0` → `0.0` | **P0** |
| **INT-11** | Step 3: E2E Single-Account | `ClientController`, `AccountService`, `Account` | End-to-end overdraft, zero, & negative withdrawals | `ACC-1001` (`balance=1000.0`, `Verified`), `amounts = 1000.01, 0.0, -50.0` | Call `handleWithdrawal` for each invalid amount | All return `"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"`; balance stays `1000.0` | **P0** |
| **INT-12** | Step 3: E2E Single-Account | `ClientController`, `AccountService`, `Account` | End-to-end `Suspended` account blocks withdrawal & transfer | `ACC-2001` (`1000.0`, `Suspended`), `ACC-1002` (`500.0`, `Verified`) | Call `handleWithdrawal("ACC-2001", 50.0)` and `handleTransfer("ACC-2001", "ACC-1002", 50.0)` | Both fail with error messages; both balances remain unchanged | **P0** |
| **INT-13** | Step 3: E2E Single-Account | `ClientController`, `AccountService`, `Account` | `Unverified` account blocks deposit, withdrawal, & transfers until verified | `ACC-5002` (`1000.0`, `Unverified`), `amount=100.0` | Attempt deposit, withdrawal, outgoing & incoming transfer while `Unverified`; call `updateStatus("Verify")`; then deposit `200.0` & withdraw `100.0` | All 4 transactions fail while `Unverified` (balances unchanged); after `Verify`, deposit & withdrawal succeed (`1100.0`) | **P0** |
| **INT-14** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | End-to-end `Closed` account blocks deposit, withdrawal, & incoming transfer | `ACC-3001` (`1000.0`, `Closed`), `ACC-1001` (`1000.0`, `Verified`) | Call `handleDeposit("ACC-3001", 100.0)`, `handleWithdrawal("ACC-3001", 50.0)`, `handleTransfer("ACC-1001", "ACC-3001", 300.0)` | All 3 fail; neither `ACC-1001` nor `ACC-3001` changes balance (no money lost) | **P0** |
| **INT-15** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | End-to-end valid transfer between two `Verified` accounts | `ACC-1001` (`1000.0`), `ACC-1002` (`500.0`), `amount=300.0` | Call `handleTransfer("ACC-1001", "ACC-1002", 300.0)` | Returns `"Transfer successful"`; `ACC-1001 == 700.0`, `ACC-1002 == 800.0` | **P0** |
| **INT-16** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | Transfer limit boundary (`$1000.00` vs `$1000.01`) | `ACC-4001` (`1500.0`, `Verified`), `ACC-1002` (`500.0`, `Verified`) | Call `handleTransfer` with `1000.01`, then `1000.00` | `1000.01` fails (balances unchanged); `1000.00` succeeds (`ACC-4001 == 500.0`, `ACC-1002 == 1500.0`) | **P0** |
| **INT-17** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | Edge case: self-transfer (`source == target`) rejected | `ACC-1001` (`1000.0`, `Verified`), `amount=100.0` | Call `handleTransfer("ACC-1001", "ACC-1001", 100.0)` | Returns `"Transfer failed: Check status, balance, or transfer limit ($1000.0)"`; balance remains `1000.0` | **P1** |
| **INT-18** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | Full account lifecycle integration | `ACC-5001` (`1000.0`, `Unverified`) | `updateStatus("Verify")` → withdraw `100`; `Violation` → withdraw `100` (fail); `Appeal` → withdraw `100`; `AdminAction` → deposit/withdraw (fail) + illegal `Appeal` | Status & transaction permissions match every lifecycle step; final status `"Closed"`, balance `800.0` | **P1** |
| **INT-19** | Step 5: Browser Cross-Page | `login.html`, `dashboard.html`, `admin.html` | Role-based cross-page routing via URL query params | Client: `ACC-1001`/`pass1234`/`Client`; Admin: `ACC-9001`/`admin99`/`Administrator` | Submit login form in Selenium for Client, then for Administrator | Navigates to `dashboard.html?account=ACC-1001` and `admin.html?admin=ACC-9001` | **P1** |
| **INT-20** | Step 5: Browser Cross-Page | `admin.html`, `localStorage`, `dashboard.html` | Live admin status update propagates to client dashboard | `ACC-1001` (`Verified` → `Suspended`) | Open `admin.html`, reset demo data, click `Suspend` on `ACC-1001`, click `(View)` link to open `dashboard.html` | `dashboard.html` reads `localStorage`, shows Orange `Suspended` badge, disables `Deposit`, `Withdraw`, & `Transfer`, keeps `View Statement` enabled | **P1** |
| **INT-21** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | `Suspended` account rejects deposit (view-only rule) | `ACC-2001` (`1000.0`, `Suspended`), `amount=100.0` | Call `handleDeposit("ACC-2001", 100.0)` | Returns `"Deposit failed: Invalid amount or account closed"`; balance remains `1000.0` | **P0** |
| **INT-22** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | Transfer to `Suspended` target fails before deducting source | `ACC-1001` (`1000.0`, `Verified`), `ACC-2001` (`1000.0`, `Suspended`), `amount=200.0` | Call `handleTransfer("ACC-1001", "ACC-2001", 200.0)` | Returns `"Transfer failed: Check status, balance, or transfer limit ($1000.0)"`; both balances stay `1000.0` *(FAILS on original `Account.java` — exposes bug)* | **P0** |
| **INT-23** | Step 4: E2E Transfers & Lifecycle | `ClientController`, `AccountService`, `Account` | Non-finite amounts (`NaN`, `Infinity`) rejected across deposit, withdraw, & transfer | `ACC-1001` (`1000.0`), `ACC-1002` (`500.0`), `amounts = NaN, +Infinity` | Call `handleDeposit`, `handleWithdrawal`, & `handleTransfer` with `Double.NaN` / `Double.POSITIVE_INFINITY` | All return failure messages; balances stay `1000.0` and `500.0` *(FAILS on original `Account.java` — exposes bug)* | **P0** |

---

## 7. What Stays Real vs. What Uses Stubs or Mocks

### Quick Glossary
- **Driver:** Code that *calls* the module being tested (here, our JUnit 5 test methods replace the missing backend caller/GUI).
- **Stub:** A fake dependency programmed to return fixed answers (e.g., `mockAccountService.depositResult = true`).
- **Mock:** Like a stub, plus it records *how* it was called so tests can verify call counts and arguments (e.g., `assertEquals(1, mockAccountService.depositCallCount)` and `assertEquals(1000.0, mockSource.lastTransferLimit)`).

| Component / File | In Top-Down Tests (Step 2) | In End-to-End Tests (Steps 1, 3, 4 & Browser) | Reason |
| :--- | :---: | :---: | :--- |
| **JUnit 5 Test Class** (`BankingIntegrationTest.java`) | **Test Driver** | **Test Driver** | Simulates GUI requests calling `ClientController`. |
| **`ClientController.java`** | **Real** | **Real** | Primary integration entry point under test. |
| **`AccountService.java`** | **Manual Mock** (`MockAccountService extends AccountService`) | **Real** | Manually mocked in Step 2 to isolate controller logic and record calls; real in Steps 1, 3, 4 to test real storage and delegation. |
| **`Account.java`** | **Manual Mock** (`MockAccount extends Account` in `INT-06`) or **Real** | **Real** | Manually mocked in `INT-06` to verify exact `$1000.0` parameter passing; real in all end-to-end tests so real math and state rules run. |
| **In-Memory `List<Account>`** | Bypassed (inside mocked service) | **Real** | Already lightweight and fast; no external DB to mock. |
| **Browser + HTML/JS (`login.html`, `dashboard.html`, `admin.html`) + `localStorage`** | Not used | **Real** (via headless Selenium) | Only a real browser executes JavaScript routing and `localStorage` syncing accurately. |
| **`TransactionProcessor.java` & `CreditScoreService.java`** | Not involved | Not involved | Not wired into `ClientController` or `AccountService` yet. |

---

## 8. Tools, Test Environment & Test Data Setup

### 8.1 Tools Fitting This Tech Stack (Already in `pom.xml`)
- **Java 17 (JDK 17+):** Matches `<maven.compiler.release>17</maven.compiler.release>`. Because `BankingIntegrationTest.java` uses plain-Java manual written mocks (`MockAccountService` and `MockAccount`), it runs cleanly on any JDK (17–23+) with zero ByteBuddy/dynamic-agent workarounds.
- **Apache Maven:** Manages dependencies, compilation, test execution, and coverage.
- **JUnit 5 (`5.10.2`):** Supports `@Nested` test groups, `@BeforeEach` setup, and clear `@DisplayName` reports.
- **Selenium WebDriver (`4.19.1`):** Uses built-in **Selenium Manager** to auto-download ChromeDriver/EdgeDriver for headless browser execution (`--headless=new`).
- **JaCoCo (`0.8.12`):** Automatically generates coverage reports under `target/site/jacoco/index.html` when `mvn test` runs.

### 8.2 Environment Setup Steps
1. Verify Java and Maven:
   ```bash
   java -version
   mvn -version
   ```
   *(If Maven is not on your system `PATH`, use IntelliJ IDEA's bundled Maven.)*
2. Verify Chrome or Microsoft Edge is installed (needed for Selenium cross-page UI integration tests).
3. Compile main and test sources from `SW-Testing/`:
   ```bash
   mvn test-compile
   ```
4. Run targeted suites:
   - Java Integration tests only: `mvn test -Dtest=BankingIntegrationTest`
   - Browser cross-page UI tests only: `mvn test -Dtest=DashboardUITest`
   - Full test suite + JaCoCo report: `mvn clean test`

### 8.3 Test Data Setup & Isolation Strategy
- **Java Integration Tests:** Create a brand-new `AccountService` and `ClientController` inside `@BeforeEach` before every test method so no balance or state leaks between tests. Standard seed dataset:
  - `ACC-1001`: `$1,000.00`, `Verified` (standard source account)
  - `ACC-1002`: `$500.00`, `Verified` (standard transfer recipient)
  - `ACC-2001`: `$1,000.00`, `Suspended` (restricted account)
  - `ACC-3001`: `$1,000.00`, `Closed` (locked account)
  - `ACC-4001`: `$1,500.00`, `Verified` (balance above `$1,000.00` to isolate transfer-limit boundary from balance limit)
- **Browser Integration Tests:** Start a fresh WebDriver session in `@BeforeEach`, quit it in `@AfterEach`, and click `#reset-data-btn` on `admin.html` before cross-page `localStorage` tests so demo accounts always start from known defaults.

---

## 9. Entry and Exit Criteria

### 9.1 Entry Criteria (Before Integration Testing Begins)
- [ ] All main classes (`Account.java`, `AccountService.java`, `ClientController.java`) and GUI pages (`login.html`, `dashboard.html`, `admin.html`) compile and load without syntax errors (`mvn test-compile` succeeds).
- [ ] Core unit behavior of `Account` and `AccountService` is agreed upon across the team (no breaking signature changes in progress).
- [ ] Test environment has JDK 17+, Maven, and headless Chrome or Edge available.
- [ ] Test data seed accounts (covering `Unverified`, `Verified`, `Suspended`, `Closed`, and `>$1000` balance) are defined.

### 9.2 Exit Criteria (Before Integration Testing Is Signed Off)
- [ ] **100% of planned P0 and P1 integration test cases** are implemented and executed.
- [ ] **Zero failing or errored tests** in `mvn clean test` (`Failures: 0, Errors: 0`).
- [ ] **Zero open Critical or High (P0/P1) integration bugs** (any P2/spec ambiguity is documented and agreed with the team).
- [ ] **JaCoCo code coverage report** (`target/site/jacoco/index.html`) generates cleanly with high line and branch coverage on `ClientController.java` and `AccountService.java`.
- [ ] All open questions impacting integration behavior are either resolved or formally documented in the project report.

---

## 10. Running Tests in CI, Bug Reporting & Retesting

### 10.1 Running Integration Tests in CI
*Current state:* This repository does **not** yet have a `.github/workflows/` CI pipeline file.

When the team adds GitHub Actions CI (e.g., `.github/workflows/ci.yml`), it should run automatically on every `push` and `pull_request` to `main`:
1. **Runner:** `ubuntu-latest` (includes Google Chrome pre-installed for headless Selenium).
2. **Setup JDK:** Install **Java 17** (Temurin) with Maven dependency caching.
3. **Fast Integration Gate:** Run `mvn test -Dtest=BankingIntegrationTest` (completes in ~2–3 seconds; fails fast if Java contracts break).
4. **Full Verification Gate:** Run `mvn clean test` (runs all JUnit, manual-mock integration, TDD, and headless Selenium UI tests and generates JaCoCo coverage).
5. **Upload Artifacts:** Archive `target/surefire-reports/` (XML test results), `target/site/jacoco/` (coverage report), and `docs/ui_screenshots/` (Selenium screenshots on failure or success) so reviewers can inspect results directly on the Pull Request.

### 10.2 How to Report Integration Bugs
Log every integration defect with enough detail that any teammate can reproduce it in under 2 minutes:
- **Bug ID & Title:** e.g., `INT-BUG-01: ClientController.handleTransfer allows transferring money from an account to itself`
- **Severity / Priority:** Critical, High, Medium, or Low.
- **Modules & Files Involved:** Exact paths and methods (e.g., `src/main/java/com/bank/ClientController.java` + `src/main/java/com/bank/Account.java`).
- **Environment:** Java version, OS, branch name, and commit hash.
- **Test Data & Steps to Reproduce:** Exact account setup and method calls (or browser clicks).
- **Expected vs. Actual Result:** Include exact return strings, balances, stack traces, or screenshots.

### 10.3 How to Retest & Close Bugs
1. **Confirm Failure First:** Reproduce the defect with a failing automated integration test (or clear Selenium step) before fixing it.
2. **Apply Fix:** Developer fixes the production class (or HTML/JS) without breaking existing method contracts.
3. **Re-run Targeted Test:** Run `mvn test -Dtest=BankingIntegrationTest` (or `DashboardUITest`) and verify the previously failing test now passes.
4. **Run Full Regression Suite:** Run `mvn clean test` to ensure the fix did not break any other module (including `CreditScoreServiceTest` and `DashboardUITest`).
5. **Verify Coverage & Close:** Check `target/site/jacoco/index.html`, record the passing commit hash in the bug report, and mark the bug **Closed**.

---

## 11. Open Questions

The following items are unclear or inconsistent in the current codebase and should be clarified with the team / instructor before expanding integration tests:

1. **Unconnected Modules (`TransactionProcessor.java` & `CreditScoreService.java`):** Neither class is currently called by `ClientController` or `AccountService`. Should they remain standalone for White-Box and TDD testing only, or should they be integrated into the transaction flow?
2. **`Unverified` Account Transactions (Confirmed Bug in Original `Account.java`):** Original `Account.java` from `origin/main` does not check `"Unverified"` in `deposit()`, `withdraw()`, or `transfer()`. Left untouched as the SUT; exposed by failing test **`INT-13`**.
3. **Deposits & Incoming Transfers on `Suspended` Accounts (Confirmed Bugs in Original `Account.java`):** Original `Account.java` only checks `Closed` in `deposit()` and in `transfer()`'s target check, violating the view-only rule. Left untouched as the SUT (`dashboard.html` enforces the UI lock); exposed by failing tests **`INT-21`** and **`INT-22`**.
4. **Self-Transfers & Non-Finite Amounts (Confirmed Bugs in Original `Account.java`):** Original `Account.java` does not check `targetAccount == this` or `Double.isFinite(amount)`. Left untouched as the SUT; exposed by failing tests **`INT-17`** and **`INT-23`**.
5. **`AccountService` Input Safety & Duplicate IDs:** `AccountService` in `SW-Testing/` uses an `ArrayList` with no duplicate check (first match wins, later duplicate silently shadowed) and no `null` guard in `addAccount()`. Should `AccountService` reject duplicate IDs and `null` accounts, or be migrated to a `Map` + `processTransfer(...)`?
6. **Transfer Limit Semantics:** `ClientController` names the field `dailyTransferLimit = 1000.0`, but currently enforces it per single transaction rather than summing multiple transfers made in the same day. Is per-transaction enforcement sufficient?
7. **Frontend ↔ Backend Connection:** Will `src/main/resources/gui/*.html` remain standalone client-side JavaScript simulations, or is a Java HTTP layer planned?
8. **Dashboard Balance Persistence in `localStorage`:** `admin.html` saves status changes to `localStorage`, and `dashboard.html` reads them, but `dashboard.html` does not write updated balances back to `localStorage` after deposits/withdrawals/transfers. Should dashboard balance updates also sync back to `admin.html`?
