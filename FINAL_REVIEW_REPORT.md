# Final QA Review & Defect Discovery Report — `DashboardUITest` & `BankingIntegrationTest`

**Project:** `banking-testing-project` (`SW-Testing/`)  
**Reviewer Role:** Senior QA / Software Testing Engineer  
**Date:** December 25, 2026  
**System Under Test (SUT):** Untouched original `Account.java`, `AccountService.java`, and `ClientController.java` from `origin/main`, plus `login.html`, `dashboard.html`, and `admin.html`.  
**Latest Verified Build (`mvn clean test`):** **`41` Tests Run — `36` Passed, `5` Failed (Exposing 5 Real Defects in Original `Account.java`), `0` Errors, `0` Skipped**

---

## 1. Executive Summary

In keeping with QA best practices for a Software Testing course, **`Account.java` was restored to its exact original `origin/main` code** rather than modifying the System Under Test to hide bugs.

- **Integration Testing (`BankingIntegrationTest.java` — 21 tests):**
  - **`16 / 21` PASS** — confirms all working behaviors (account storage/lookup, top-down manual-mock controller contracts, valid deposits/withdrawals/transfers, zero/negative amounts, overdrafts, `Closed` blocks, `Suspended` withdrawals/outgoing transfers, `$1,000.00` limit boundary, and full lifecycle).
  - **`5 / 21` FAIL (`INT-13`, `INT-17`, `INT-21`, `INT-22`, `INT-23`)** — each failure catches a **real defect** where the original `Account.java` wrongly returns `true` (`"Deposit successful"` or `"Transfer successful"`) when the requirements demand rejection.
- **UI Testing (`DashboardUITest.java` — 12 tests):** **`12 / 12` PASS** across `login.html`, `dashboard.html`, and `admin.html` in headless Chrome.
- **TDD Regression Suite (`CreditScoreServiceTest.java` — 8 tests):** **`8 / 8` PASS**.

---

## 2. Real `mvn clean test` Results

| Test Suite | File Path | Run | Pass | Fail | Errors |
| :--- | :--- | :---: | :---: | :---: | :---: |
| `StorageAndLookupFoundationTests` (`INT-01`–`INT-02`) | `src/test/java/com/bank/integration/BankingIntegrationTest.java` | 2 | 2 | 0 | 0 |
| `TopDownControllerContractTests` (`INT-03`–`INT-06`) | `src/test/java/com/bank/integration/BankingIntegrationTest.java` | 4 | 4 | 0 | 0 |
| `EndToEndSingleAccountTests` (`INT-07`–`INT-13`) | `src/test/java/com/bank/integration/BankingIntegrationTest.java` | 7 | 6 | **1** | 0 |
| `EndToEndTransfersAndLifecycleTests` (`INT-14`–`INT-18`, `INT-21`–`INT-23`) | `src/test/java/com/bank/integration/BankingIntegrationTest.java` | 8 | 4 | **4** | 0 |
| `DashboardUITest` (`UI01`–`UI12`, incl. `INT-19`–`INT-20`) | `src/test/java/com/bank/ui/DashboardUITest.java` | 12 | 12 | 0 | 0 |
| `CreditScoreServiceTest` (TDD) | `src/test/java/com/bank/tdd/CreditScoreServiceTest.java` | 8 | 8 | 0 | 0 |
| **Total** | — | **41** | **36** | **5** | **0** |

---

## 3. Five Real Bugs Exposed in Untouched Original `Account.java` (`origin/main`)

Every failing integration test below proves a concrete defect in `SW-Testing/src/main/java/com/bank/Account.java`:

| Defect ID | Failing Test | Severity | Expected (Requirement) | Actual Result (Original `Account.java`) | Exact Root Cause in `Account.java` |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **SUT-BUG-01** | **`INT-13`** | **Critical** | `Unverified` account must reject deposits, withdrawals, and transfers until admin verifies (`Guidelines` p. 2) | Returned `"Deposit successful"` (and allows withdraw & transfer on `Unverified`) | `deposit()` (line 21), `withdraw()` (line 29), and `transfer()` (line 40) never check `"Unverified"` (or `!"Verified".equals(status)`). |
| **SUT-BUG-02** | **`INT-17`** | **High** | Self-transfer (`ACC-1001 → ACC-1001`) must be rejected with `"Transfer failed..."` | Returned `"Transfer successful"` | `transfer()` (line 46) checks `targetAccount == null \|\| targetAccount.getStatus().equals("Closed")` but omits `targetAccount == this`. |
| **SUT-BUG-03** | **`INT-21`** | **Critical** | `Suspended` account is view-only (`PDF` p. 8, `Guidelines` p. 2) — deposit must fail | Returned `"Deposit successful"` and increased balance | `deposit()` (line 21) only checks `status.equals("Closed") \|\| amount <= 0`; `"Suspended"` is never blocked. |
| **SUT-BUG-04** | **`INT-22`** | **Critical** | Transfer into a `Suspended` target must fail before deducting money from source | Returned `"Transfer successful"`, deducting from source and crediting the `Suspended` target | `transfer()` (line 46) only checks `targetAccount.getStatus().equals("Closed")`; `"Suspended"` target is not blocked. |
| **SUT-BUG-05** | **`INT-23`** | **High** | Non-finite amounts (`Double.NaN`, `Double.POSITIVE_INFINITY`) must be rejected without corrupting balances | Returned `"Deposit successful"` and corrupted balance to `NaN` / `Infinity` | `amount <= 0` evaluates to `false` for `Double.NaN` and `+Infinity`; no `Double.isFinite(amount)` guard exists in `deposit()`, `withdraw()`, or `transfer()`. |

---

## 4. Requirements Compliance Checklist (`term_project_Fall_2026.pdf` & `Guidelines .docx`)

### 4.1 UI Testing (Section C — `DashboardUITest.java`: `12 / 12` Passing)
- [x] **Page 1 (`login.html`):** Client ID (`ACC-XXXX`, 8 chars), Password/PIN (`4–8` alphanumeric), Role Selection, exact error strings, and role routing (`UI01`–`UI03`).
- [x] **Page 2 (`dashboard.html`):** Read-only summary fields, Green/Orange/Red status badges, `Verified` deposit/withdraw/transfer flows, `Suspended` & `Closed` button locking (Deposit, Withdraw, Transfer disabled; View Statement active), inline input validation (`""`, `"abc"`, `"0"`, `"-50"`), overdraft, `$1,000` limit, and stale notification reset (`UI04`–`UI10`).
- [x] **Page 3 (`admin.html`) & Live Lockout:** Client account table, valid transitions, illegal transition blocking (`Closed → Appeal`), Audit Log, and real-time `localStorage` lockout reflected in `dashboard.html` (`UI11`–`UI12`).
- [x] **UI Bug List Artifact:** Bullet-format report with screenshots and QA notes in `docs/4_UI_Bug_List.md`.

### 4.2 Integration Testing (`BankingIntegrationTest.java`: `16` Passing + `5` Defect-Exposing Failures)
- [x] Simulates `GUI → ClientController → AccountService → Account` (`PDF` pp. 1, 9).
- [x] Uses manual written mocks (`MockAccountService extends AccountService`, `MockAccount extends Account`) to stub return values and verify call counts & arguments in Step 2 (`INT-03`–`INT-06`).
- [x] Tests real integrated Java modules in Steps 1, 3, and 4 (`INT-01`–`INT-02`, `INT-07`–`INT-18`, `INT-21`–`INT-23`).
- [x] Exposes and documents all 5 real defects in original `Account.java` without weakening test assertions.

---

## 5. Additional Code Risks & Minor Observations (Not Modified)

1. **`AccountService.java` (`origin/main`):** `addAccount(null)` causes a `NullPointerException` on subsequent `findAccount(...)` calls, and duplicate account numbers are silently shadowed (`INT-02` documents first-match-wins behavior).
2. **`Account.updateStatus(null)` (`origin/main`):** Passing `null` throws a `NullPointerException` (no null guard before `switch (trigger)`), and trigger names follow `PDF` p. 3 (`Verify`, `Violation`, `AdminAction`, `Appeal`) rather than `Guidelines` p. 2 aliases (`AdminVerify`, `AdminReject`, `AdminClose`).
3. **`ClientController.java` (`origin/main`):** `handleDeposit` error text (`"Deposit failed: Invalid amount or account closed"`) does not mention `Suspended`/`Unverified`, `handleTransfer` formats `$1000.0` instead of `$1,000.00`, and `dailyTransferLimit` is checked per transaction rather than cumulatively per day.
4. **`dashboard.html`:** Reads status/balance from `localStorage` (`admin.html`), but does not write updated balances back to `localStorage` after transactions.
5. **Minor Test Polish Opportunities:** `INT-05` tests `target == null` (not `source == null`); `DashboardUITest` could optionally add explicit checks for `dashboard.html?status=Unverified`, empty/self-transfer recipient input, and exact 4-char password boundary.
6. **Workspace Hygiene:** A stale duplicate `src/` folder still exists in the outer `c:\Users\hossa\Desktop\sw testing\` folder outside `SW-Testing/`.
