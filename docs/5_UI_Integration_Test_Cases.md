# Structured Test Case Documents: UI Testing (Section C) & Integration Testing

> **Artifact Alignment:** Fulfills **Test Case Documents (Structured Tables)** from `term_project_Fall_2026.md` (Testing Artifacts Overview) for Member 5's scope, ready to merge into the team's Master Test Case Document.  
> **Execution Summary:** **33 Automated UI & Integration Tests** — **12 / 12** Selenium WebDriver UI tests (`DashboardUITest.java`) + **21** JUnit 5 Integration tests with manual written mocks (`BankingIntegrationTest.java`: **16 PASS**, **5 FAIL** intentionally exposing real bugs in untouched original `Account.java`).

---

## Table 1: Manual UI & UX Testing Checklist (`login.html`, `dashboard.html`, `admin.html`)

| Check ID | Page | UI Element / UX Rule Checked | State / Condition | Expected Behavior | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **MC01** | `login.html` | Client ID blank validation | Client ID = `""` | Displays `'Client ID cannot be blank.'` in `#login-error`; stays on login page | Exact message displayed; form submission blocked | **PASS** |
| **MC02** | `login.html` | Client ID format validation (`ACC-XXXX`) | Client ID = `"12345"` | Displays `'Invalid format. Expected format: ACC-XXXX.'` | Exact message displayed; form submission blocked | **PASS** |
| **MC03** | `login.html` | Password length & character validation | `< 4`, `> 8`, or special chars (`@`) | Displays exact Guidelines error message for each rule | All 3 exact messages displayed properly | **PASS** |
| **MC04** | `login.html` | Role selection & routing | Unselected / `Client` / `Administrator` | Error if unselected; `Client → dashboard.html`; `Administrator → admin.html` | Exact error shown; both routes redirect accurately | **PASS** |
| **MC05** | `dashboard.html` | Account Summary read-only fields | Any state | `Client Name`, `Account Number`, and formatted `Balance` (`$1,000.00`) are `readonly` | All 3 fields visibly styled read-only and non-editable | **PASS** |
| **MC06** | `dashboard.html` | Dynamic Status Badge colors | `Verified`, `Suspended`, `Closed` | Green (`Verified`), Orange (`Suspended`), Red (`Closed`) | Exact colors rendered dynamically per state | **PASS** |
| **MC07** | `dashboard.html` | `Verified` button availability | `Verified` | `Deposit`, `Withdraw`, `Transfer`, `View Statement` all enabled | All 4 buttons enabled and clickable | **PASS** |
| **MC08** | `dashboard.html` | `Suspended` button locking | `Suspended` | `Withdraw` and `Transfer` visually greyed out with `disabled` attribute; `View Statement` enabled | `Withdraw` and `Transfer` disabled; `View Statement` active | **PASS** |
| **MC09** | `dashboard.html` | `Closed` button locking | `Closed` | `Deposit`, `Withdraw`, `Transfer` all disabled; `View Statement` enabled | All 3 transaction buttons disabled; `View Statement` active | **PASS** |
| **MC10** | `dashboard.html` | Inline amount validation | `""`, `"abc"`, `"0"`, `"-50"` | Red error message displayed in `#notification-box`; balance unchanged | Exact validation errors shown; balance stays `$1,000.00` | **PASS** |
| **MC11** | `dashboard.html` | Notification reset & `$1,000` transfer limit | Valid deposit → overdraft / `$1,000.01` transfer | Prior `"Deposit successful"` cleared; overdraft & over-limit transfer rejected | Stale success text cleared; exact error messages displayed | **PASS** |
| **MC12** | `dashboard.html` | Button label & punctuation UX check | All states | `"View Statement"` (no stray period) and `"Deposit successful"` (consistent) | Clean labels and consistent punctuation verified | **PASS** |
| **MC13** | `admin.html` | Client Account Table & Audit Log | Initial load & transitions | Shows Account Number, Owner, Balance, Status badge, 4 action buttons, and Audit Log | All columns, badges, buttons, and timestamped log entries visible | **PASS** |
| **MC14** | `admin.html` → `dashboard.html` | Illegal transition blocking & real-time lockout | `Appeal` on `Closed`; `Suspend` on `ACC-1001` | Illegal transition blocked & logged; suspending `ACC-1001` locks out `dashboard.html` | `Closed → Appeal` blocked; `ACC-1001` immediately locked on dashboard | **PASS** |

---

## Table 2: Automated Selenium WebDriver UI Test Cases (`DashboardUITest.java`)

| Test ID | Test Method | Page & Precondition | Input / Action | Expected Output & Assertions | Actual Output | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **UI01** | `ui01_loginClientIdValidation` | `login.html` loaded | Submit `""` then `"12345"` with valid password & `Client` role | `#login-error` displays `'Client ID cannot be blank.'` then `'Invalid format. Expected format: ACC-XXXX.'`; stays on `login.html` | Exact messages asserted; stays on `login.html`; screenshot saved | **PASS** |
| **UI02** | `ui02_loginPasswordValidation` | `login.html`, Client ID `ACC-1001`, role `Client` | Submit passwords `"123"`, `"123456789"`, `"ab@12"` | Displays `'Password must be at least 4 characters long.'`, `'Password cannot exceed 8 characters.'`, `'Password must contain alphanumeric characters only.'` | All 3 exact validation messages matched | **PASS** |
| **UI03** | `ui03_loginRoleValidationAndRouting` | `login.html`, valid credentials | Submit without role; then select `Client`; then select `Administrator` | Shows `'Please select a user role.'`; `Client` redirects to `dashboard.html`; `Administrator` redirects to `admin.html` | Error shown and both role redirects verified via `WebDriverWait` | **PASS** |
| **UI04** | `ui04_dashboardSummaryAndStatusColors` | `dashboard.html` loaded for `Verified`, `Suspended`, `Closed` | Inspect `#client-name`, `#account-number`, `#account-balance`, `#account-status` | Summary shows `John Doe`, `ACC-1001`, `$1,000.00`; status badge has `status-verified` (Green), `status-suspended` (Orange), `status-closed` (Red) | All fields, labels, and CSS color classes matched | **PASS** |
| **UI05** | `ui05_verifiedStateButtonsAndDepositFlow` | `dashboard.html?status=Verified&balance=1000` | Check all 4 buttons enabled; enter `"200"`, click `Deposit` | All 4 `isEnabled() == true`; balance updates to `"$1,200.00"`; `#notification-box` shows `"Deposit successful"` | All assertions passed | **PASS** |
| **UI06** | `ui06_verifiedWithdrawAndTransferFlow` | `dashboard.html?status=Verified&balance=1000` | Withdraw `"150"`; then transfer `"100"` to `ACC-1002` | Balance becomes `"$850.00"` (`"Withdrawal successful"`), then `"$750.00"` (`"Transfer successful"`) | Balances and notifications matched exactly | **PASS** |
| **UI07** | `ui07_suspendedStateDisablesWithdrawAndTransfer` | `dashboard.html?status=Suspended&balance=1000` | Inspect status & button `isEnabled()` | Status `"Suspended"`; `withdrawBtn` & `transferBtn` disabled (`false`); `statementBtn` enabled (`true`) | Exact button states asserted; screenshot saved | **PASS** |
| **UI08** | `ui08_closedStateDisablesAllTransactionButtons` | `dashboard.html?status=Closed&balance=1000` | Inspect status & button `isEnabled()` | Status `"Closed"`; `depositBtn`, `withdrawBtn`, `transferBtn` all disabled (`false`); `statementBtn` enabled (`true`) | Exact button states asserted; screenshot saved | **PASS** |
| **UI09** | `ui09_invalidInputValidationErrors` | `dashboard.html?status=Verified&balance=1000` | Submit Deposit with `""`, `"abc"`, `"0"`, `"-50"` | Inline validation errors shown (`"Error: Amount is required"`, `"Error: Invalid numeric amount"`, `"Error: Amount must be greater than zero"`); balance stays `"$1,000.00"` | All 4 error cases matched with unchanged balance | **PASS** |
| **UI10** | `ui10_overdraftTransferLimitNotificationResetAndStatements` | `dashboard.html?status=Verified&balance=1500` | Deposit `"100"` → withdraw `"99999"` → transfer `"1000.01"` → click `View Statement` in all 3 states | Stale `"Deposit successful"` cleared by withdrawal error; `$1000.01` rejected with transfer limit error; `#statement-panel` visible in all 3 states | All checks passed across all states | **PASS** |
| **UI11** | `ui11_adminStateTransitionsAndIllegalTransitionBlocking` | `admin.html` reset to default 4 accounts | `Verify` `ACC-1002`; `Appeal` `ACC-2001`; `Appeal` `Closed` `ACC-3001` | Valid transitions update badges to `Verified`; illegal `Closed → Appeal` blocked, status stays `Closed`, Audit Log records `BLOCKED` | All transitions & illegal block verified; screenshot saved | **PASS** |
| **UI12** | `ui12_adminSuspendImmediatelyLocksClientDashboard` | `admin.html` reset (`ACC-1001` is `Verified`) | Click `Suspend` on `ACC-1001`, then click `(View)` link to open `dashboard.html` | `ACC-1001` turns `Suspended` (Orange); `dashboard.html` loads `Suspended` with `Withdraw` and `Transfer` disabled | Live cross-page lockout verified end-to-end | **PASS** |

---

## Table 3: Integration Test Cases (`BankingIntegrationTest.java`)

| Test ID | Step / Type | Precondition | Input / Simulated Flow | Expected Output & Mock Verification | Actual Output | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **INT-01** | Step 1 (Storage & Lookup) | Real `AccountService` with `ACC-1001` (`$1000`, `Verified`) | `findAccount("ACC-1001")` and `findAccount("ACC-9999")` | Returns matching `Account` for `ACC-1001`; `null` for `ACC-9999` | Matched | **PASS** |
| **INT-02** | Step 1 (Edge Case) | Real `AccountService` | `findAccount(null)`; add duplicate `"ACC-1001"` (`$2500`, `Suspended`) | `null` lookup returns `null`; duplicate returns first registered match (`$1000`, `Verified`) | Matched | **PASS** |
| **INT-03** | Step 2 (Manual Mock) | `MockAccountService` injected into `ClientController` | `depositResult = true` (`250.0`), then `false` (`-50.0`) | Returns `"Deposit successful"`, then failure message; `depositCallCount == 2`, recorded args match | Exact messages & call counts verified | **PASS** |
| **INT-04** | Step 2 (Manual Mock) | `MockAccountService` injected into `ClientController` | `withdrawalResult = true`, then `false` (`100.0`) | Returns `"Withdrawal successful"`, then failure message; `withdrawalCallCount == 2` | Exact messages & call counts verified | **PASS** |
| **INT-05** | Step 2 (Manual Mock) | `MockAccountService` stubs `ACC-1001`, omits `ACC-9999` | `handleTransfer("ACC-1001", "ACC-9999", 100.0)` | Returns `"Transfer failed: Account not found"`; `findAccountCallCount == 2`; source unchanged | Matched | **PASS** |
| **INT-06** | Step 2 (Manual Mock) | `MockAccount` (`ACC-1001`) + real `target` stubbed in `MockAccountService` | `transferResult = true` (`200.0`), then `false` (`1500.0`) | Maps success/failure; `transferCallCount == 2`, `lastTransferLimit == 1000.0` | Exact `$1000.0` limit & calls verified | **PASS** |
| **INT-07** | Step 3 (End-to-End) | Real stack; `ACC-1001` (`$1000`, `Verified`) | `handleDeposit("ACC-1001", 200.0)` | `"Deposit successful"`; balance == `1200.0` | Matched | **PASS** |
| **INT-08** | Step 3 (End-to-End) | Real stack; `ACC-1001` (`$1000`, `Verified`) | `handleDeposit` with `0.0` and `-50.0` | Both fail; balance stays `1000.0` | Matched | **PASS** |
| **INT-09** | Step 3 (End-to-End) | Real stack; unregistered `ACC-9999` | `handleDeposit` & `handleWithdrawal` on `ACC-9999` | Both return failure messages safely; no exception | Matched | **PASS** |
| **INT-10** | Step 3 (End-to-End) | Real stack; `ACC-1001` (`$1000`, `Verified`) | Withdraw `50.0`, then exact `950.0` | Both `"Withdrawal successful"`; balance `950.0 → 0.0` | Matched | **PASS** |
| **INT-11** | Step 3 (End-to-End) | Real stack; `ACC-1001` (`$1000`, `Verified`) | Withdraw `1000.01`, `0.0`, `-50.0` | All fail; balance stays `1000.0` | Matched | **PASS** |
| **INT-12** | Step 3 (End-to-End) | Real stack; `ACC-2001` (`$1000`, `Suspended`) | Withdraw `50.0` & transfer `50.0` out | Both fail; balances unchanged | Matched | **PASS** |
| **INT-13** | Step 3 (Bug Trap) | Real stack; `ACC-5002` (`$1000`, `Unverified`) | Deposit, withdraw, transfer out/in while `Unverified` | All must fail until `Verify` | Returned `"Deposit successful"` *(exposes bug in original `Account.java`)* | **FAIL (Bug)** |
| **INT-14** | Step 4 (End-to-End) | Real stack; `ACC-3001` (`$1000`, `Closed`) | Deposit, withdraw, & incoming transfer from `ACC-1001` | All 3 fail; zero money lost | Matched | **PASS** |
| **INT-15** | Step 4 (End-to-End) | Real stack; `ACC-1001` (`$1000`), `ACC-1002` (`$500`) | `handleTransfer("ACC-1001", "ACC-1002", 300.0)` | `"Transfer successful"`; balances `700.0` & `800.0` | Matched | **PASS** |
| **INT-16** | Step 4 (End-to-End) | Real stack; `ACC-4001` (`$1500`) → `ACC-1002` (`$500`) | Transfer `1000.01`, then `1000.00` | `1000.01` fails; `1000.00` succeeds (`500.0` & `1500.0`) | Matched | **PASS** |
| **INT-17** | Step 4 (Bug Trap) | Real stack; `ACC-1001` (`$1000`, `Verified`) | `handleTransfer("ACC-1001", "ACC-1001", 100.0)` | Self-transfer must fail | Returned `"Transfer successful"` *(exposes bug in original `Account.java`)* | **FAIL (Bug)** |
| **INT-18** | Step 4 (End-to-End) | Fresh `ACC-5001` (`$1000`, `Unverified`) | `Verify → Violation → Appeal → AdminAction → illegal Appeal` | Permissions match every state; final `Closed`, balance `800.0` | Matched | **PASS** |
| **INT-21** | Step 4 (Bug Trap) | Real stack; `ACC-2001` (`$1000`, `Suspended`) | `handleDeposit("ACC-2001", 100.0)` | Must fail (view-only rule) | Returned `"Deposit successful"` *(exposes bug in original `Account.java`)* | **FAIL (Bug)** |
| **INT-22** | Step 4 (Bug Trap) | Real stack; `ACC-1001` → `ACC-2001` (`Suspended`) | `handleTransfer("ACC-1001", "ACC-2001", 200.0)` | Must fail with both balances unchanged | Returned `"Transfer successful"` *(exposes bug in original `Account.java`)* | **FAIL (Bug)** |
| **INT-23** | Step 4 (Bug Trap) | Real stack; `ACC-1001` (`$1000`, `Verified`) | Deposit/withdraw/transfer `Double.NaN` & `+Infinity` | Must fail without corrupting balances | Returned `"Deposit successful"` *(exposes bug in original `Account.java`)* | **FAIL (Bug)** |
