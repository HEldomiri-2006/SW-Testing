# How Integration Testing & UI Testing Work in Our Banking Project

This guide explains **exactly how your Integration Testing and UI Testing work** in `SW-Testing/`, how every file connects together, what each test verifies, and how to explain your work clearly in a presentation or instructor Q&A.

---

## 1. Big Picture: Integration Testing vs. UI Testing

Both testing types check how the system behaves from the user's perspective, but at **different layers**:

```text
┌──────────────────────────────────────────────────────────────────────┐
│  UI TESTING (Selenium WebDriver — DashboardUITest.java, 12 tests)    │
│  Real headless Chrome/Edge browser driving:                          │
│    login.html  ──►  dashboard.html  ◄──(localStorage)──►  admin.html │
└──────────────────────────────────────────────────────────────────────┘
                                 │
              (Simulates the same user flows in Java)
                                 ▼
┌──────────────────────────────────────────────────────────────────────┐
│  INTEGRATION TESTING (JUnit 5 + Mockito — BankingIntegrationTest,    │
│  15 tests)                                                           │
│    ClientController  ──►  AccountService  ──►  Account               │
└──────────────────────────────────────────────────────────────────────┘
```

| Aspect | Integration Testing | UI Testing |
| :--- | :--- | :--- |
| **Test File** | `src/test/java/com/bank/integration/BankingIntegrationTest.java` | `src/test/java/com/bank/ui/DashboardUITest.java` |
| **Code Under Test** | `ClientController.java`, `AccountService.java`, `Account.java` | `login.html`, `dashboard.html`, `admin.html` |
| **Tools Used** | JUnit 5 + **Mockito** | JUnit 5 + **Selenium WebDriver** (Headless Chrome / Edge) |
| **Total Tests** | **15 tests** (`IT01`–`IT15`) | **12 tests** (`UI01`–`UI12`) |
| **Main Purpose** | Verify Java layers talk to each other correctly, pass the right parameters, update balances/states, and return the right messages | Verify real browser behavior: input validation, status badge colors, disabled buttons per state, notifications, routing, and live admin lockout |

---

## 2. Part 1: How Integration Testing Works (`BankingIntegrationTest.java`)

### 2.1 The 3 Java Layers Being Integrated
When a user triggers a transaction in the backend, data flows through three classes (pulled from `origin/main`):

1. **`ClientController`** — Entry point for UI actions:
   - `handleDeposit(accountNumber, amount)` → calls `accountService.processDeposit(...)` → returns `"Deposit successful"` or `"Deposit failed: Invalid amount or account closed"`.
   - `handleWithdrawal(accountNumber, amount)` → calls `accountService.processWithdrawal(...)` → returns `"Withdrawal successful"` or `"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"`.
   - `handleTransfer(sourceAccNo, targetAccNo, amount)` → looks up both accounts via `accountService.findAccount(...)`, checks if either is `null` (`"Transfer failed: Account not found"`), then calls `source.transfer(target, amount, 1000.0)` using `dailyTransferLimit = 1000.0`.
2. **`AccountService`** — Stores accounts in a `List<Account>` (`addAccount`, `findAccount`) and coordinates `processDeposit` and `processWithdrawal`.
3. **`Account`** — Holds `accountNumber`, `balance`, and `status` (`Unverified`, `Verified`, `Suspended`, `Closed`), enforces deposit/withdraw/transfer rules, and executes `updateStatus(trigger)`.

---

### 2.2 Why `BankingIntegrationTest` Has Two `@Nested` Groups

#### Group A: Mocked Collaboration Tests with Mockito (`IT01`–`IT06`)

**How Mockito works here:**
- `@ExtendWith(MockitoExtension.class)` turns on Mockito for JUnit 5.
- `@Mock private AccountService mockAccountService;` creates a **fake** `AccountService` whose return values we control.
- `@InjectMocks private ClientController controller;` automatically creates a real `ClientController` and passes `mockAccountService` into its constructor.
- `when(mockAccountService.processDeposit("ACC-1001", 250.0)).thenReturn(true);` tells the fake service what to return.
- `verify(mockAccountService, times(1)).processDeposit("ACC-1001", 250.0);` proves `ClientController` actually called the service with the exact right arguments once.

**Why use mocks?**  
They isolate the **contract between `ClientController` and `AccountService`/`Account`**. Even without a database or real list of accounts, we prove that the controller calls the right methods, passes the exact `$1000.0` transfer limit, and converts `true`/`false` into the exact right GUI messages.

| Test ID | What Is Mocked / Stubbed | What Is Verified |
| :--- | :--- | :--- |
| **IT01** | `mockAccountService.processDeposit("ACC-1001", 250.0)` → `true` | Returns `"Deposit successful"` and `processDeposit` was called exactly once |
| **IT02** | `mockAccountService.processDeposit("ACC-1001", -50.0)` → `false` | Returns `"Deposit failed: Invalid amount or account closed"` |
| **IT03** | `mockAccountService.processWithdrawal("ACC-1001", 100.0)` → `true` | Returns `"Withdrawal successful"` and `processWithdrawal` was called once |
| **IT04** | `mockAccountService.processWithdrawal("ACC-1001", 100.0)` → `false` | Returns `"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"` |
| **IT05** | `findAccount("ACC-1001")` → real account; `findAccount("ACC-9999")` → `null` | Returns `"Transfer failed: Account not found"`, source balance stays `$1000.0`, both lookups happened |
| **IT06** | `findAccount` returns a **mocked `Account`** (`mockSource`); stubs `transfer(..., 1000.0)` returning `true` then `false` | Proves `ClientController` passes the exact `$1000.0` daily limit to `Account.transfer(...)` and maps both success and failure messages |

---

#### Group B: Real End-to-End Integration Tests (`IT07`–`IT15`)

**Why real objects too?**  
Mocks only prove *communication* happened. Group B wires the **real `ClientController` → real `AccountService` → real `Account`** objects together (zero mocks) so we prove that actual balances, transfers, boundaries, and state transitions work end-to-end.

In `@BeforeEach setUp()`, every test starts with a clean, fresh `AccountService` containing 5 real accounts:
- `ACC-1001`: `$1,000.00` — `Verified`
- `ACC-1002`: `$500.00` — `Verified`
- `ACC-2001`: `$1,000.00` — `Suspended`
- `ACC-3001`: `$1,000.00` — `Closed`
- `ACC-4001`: `$1,500.00` — `Verified` (used to test the `$1,000.00` transfer limit separately from balance)

| Test ID | End-to-End Scenario | Expected Outcome Checked |
| :--- | :--- | :--- |
| **IT07** | Deposit `$200` to `ACC-1001` | `"Deposit successful"` + balance becomes `1200.0` |
| **IT08** | Withdraw `$50` from `ACC-1001` | `"Withdrawal successful"` + balance becomes `950.0` |
| **IT09** | Overdraft (`$1500`) & negative (`-$50`) withdrawal on `ACC-1001` | Both fail with withdrawal error + balance remains `1000.0` |
| **IT10** | Withdraw `$50` from `Suspended` account (`ACC-2001`) | Blocked with failure message + balance remains `1000.0` |
| **IT11** | Deposit (`$100`) & withdraw (`$50`) on `Closed` account (`ACC-3001`) | Both blocked + balance remains `1000.0` |
| **IT12** | Transfer `$300` from `ACC-1001` to `ACC-1002` | `"Transfer successful"` + balances become `700.0` and `800.0` |
| **IT13** | Transfer `$300` from `ACC-1001` to `Closed` `ACC-3001` | Fails cleanly + **no money lost** (`1000.0` and `1000.0`) |
| **IT14** | Transfer limit boundary on `ACC-4001` (`$1500` balance) | `$1000.01` rejected; `$1000.00` succeeds (`500.0` and `1500.0`) |
| **IT15** | Full lifecycle on `ACC-5001` (`Unverified` → `Verify` → `Violation` → `Appeal` → `AdminAction` → illegal `Appeal`) | Withdraw works only while `Verified`, blocked when `Suspended`/`Closed`, and `Appeal` cannot reopen a `Closed` account |

**Run only Integration Tests:**
```bash
mvn test -Dtest=BankingIntegrationTest
```

---

## 3. Part 2: How UI Testing Works (`DashboardUITest.java` + 3 HTML Pages)

### 3.1 How Selenium WebDriver Drives the Browser
Selenium automates a real web browser just like a human user—except fast, repeatable, and invisible (headless):

1. **Browser Startup (`@BeforeEach setUp()`):**
   - Launches `ChromeDriver` with `--headless=new` (no popup window), `--window-size=1280,900`, and `--disable-gpu`.
   - If Chrome isn't available, automatically falls back to Microsoft `EdgeDriver`.
   - Configures `implicitlyWait(3s)` and `WebDriverWait(5s)` to wait cleanly for page redirects (like `login.html` → `dashboard.html`).
2. **Loading Local HTML Without a Web Server (`guiUrl(...)`):**
   - Converts `src/main/resources/gui/<file>` into a `file:///...` URI and appends query parameters (e.g., `dashboard.html?account=ACC-2001&balance=1000&status=Suspended`), so every test can jump directly into any account state deterministically.
3. **Interacting & Asserting:**
   - Finds DOM elements by stable HTML IDs (`driver.findElement(By.id("withdraw-btn"))`).
   - Simulates user typing (`sendKeys("200")`) and clicks (`click()`).
   - Verifies UI rules:
     - **Button state:** `assertFalse(withdrawBtn.isEnabled())`
     - **Displayed text / value:** `assertEquals("$1,200.00", balanceField.getAttribute("value"))`
     - **Dynamic CSS badge colors:** `assertTrue(statusEl.getAttribute("class").contains("status-suspended"))`
     - **Page navigation:** `wait.until(ExpectedConditions.urlContains("admin.html"))`
4. **Automatic Screenshot Evidence (`captureScreenshot(...)`):**
   - Uses `((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE)` to save proof PNGs into `docs/ui_screenshots/`.
5. **Cleanup (`@AfterEach tearDown()`):**
   - Always runs `driver.quit()` so browser processes are cleanly terminated after each test.

---

### 3.2 The 3 Web Pages Tested (`src/main/resources/gui/`)

1. **`login.html` — Login & Role Selection**
   - Validates Client ID (`#client-id`): non-blank + regex `/^ACC-\d{4}$/`.
   - Validates Password/PIN (`#password`): 4–8 characters + alphanumeric only (`/^[A-Za-z0-9]+$/`).
   - Validates Role radio selection (`#role-client`, `#role-admin`).
   - Displays exact inline errors in `#login-error`.
   - Routes `Client` → `dashboard.html?account=...` and `Administrator` → `admin.html?admin=...`.

2. **`dashboard.html` — Client Account Dashboard**
   - Read-only **Account Summary**: `#client-name`, `#account-number`, `#account-balance` (currency-formatted `$1,000.00`), and dynamic color-coded `#account-status` badge (**Green** `.status-verified`, **Orange** `.status-suspended`, **Red** `.status-closed`).
   - **State-based button locking (`applyStatusUI()`):**
     - `Verified`: `Deposit`, `Withdraw`, `Transfer`, `View Statement` all enabled.
     - `Suspended`: `Withdraw` and `Transfer` **disabled**; `View Statement` enabled.
     - `Closed`: `Deposit`, `Withdraw`, and `Transfer` **disabled**; `View Statement` enabled.
   - **Transaction Panel:** Validates `#amount-input` (rejects blank, `"abc"`, `0`, negative), checks overdraft and `$1,000.00` daily transfer limit, resets `#notification-box` on every click (preventing stale `"Deposit successful"` banners), and logs transactions into `#statement-panel`.
   - Reads account state from browser `localStorage` (`bankingSystemAccounts`) when updated by `admin.html` (or URL query parameters when testing specific states directly).

3. **`admin.html` — Admin Approval & Account Management**
   - Displays all demo accounts (`ACC-1001`–`ACC-3001`) with per-row `Verify`, `Suspend`, `Appeal`, and `Close` buttons.
   - Strictly enforces the **State Transition Matrix** (e.g., blocks `Appeal` on a `Closed` account, shows a red alert in `#admin-notification`, and records `BLOCKED` in `#audit-log`).
   - Writes updated statuses to `localStorage` (`bankingSystemAccounts`), so clicking `(View)` (`#open-dashboard-ACC-1001`) immediately opens `dashboard.html` with that account's buttons locked out.

---

### 3.3 All 12 Automated UI Tests (`UI01`–`UI12`)

| Group | Test ID | What It Tests | Key Assertions |
| :--- | :--- | :--- | :--- |
| **Login** | **UI01** | Blank & malformed Client ID (`""`, `"12345"`) | Shows `"Client ID cannot be blank."` and `"Invalid format. Expected format: ACC-XXXX."`; stays on `login.html`; captures `ui_login_validation.png` |
| **Login** | **UI02** | Password boundaries (`"123"`, `"123456789"`, `"ab@12"`) | Rejects `< 4`, `> 8`, and special characters with exact error strings |
| **Login** | **UI03** | Missing role & valid routing | Rejects unselected role; `Client` redirects to `dashboard.html`; `Administrator` redirects to `admin.html` |
| **Dashboard** | **UI04** | Summary fields & dynamic status colors | Checks `John Doe`, `ACC-1001`, `$1,000.00`, and Green/Orange/Red CSS classes for `Verified`/`Suspended`/`Closed` |
| **Dashboard** | **UI05** | `Verified` buttons + valid deposit (`200`) | All 4 buttons enabled; balance updates to `$1,200.00`; notification shows `"Deposit successful"` |
| **Dashboard** | **UI06** | `Verified` withdrawal (`150`) & transfer (`100`) | Balance updates `$1,000 → $850 → $750` with `"Withdrawal successful"` and `"Transfer successful"` |
| **Dashboard** | **UI07** | `Suspended` lockout | `Withdraw` & `Transfer` disabled (`!isEnabled()`); `View Statement` enabled; captures `ui_dashboard_suspended.png` |
| **Dashboard** | **UI08** | `Closed` lockout | `Deposit`, `Withdraw`, & `Transfer` all disabled; `View Statement` enabled; captures `ui_dashboard_closed.png` |
| **Dashboard** | **UI09** | Invalid amounts (`""`, `"abc"`, `"0"`, `"-50"`) | Shows exact inline errors in `#notification-box`; balance remains `$1,000.00` |
| **Dashboard** | **UI10** | Overdraft, `$1000` transfer limit, stale notification reset, statements | Deposit sets `"Deposit successful"`, overdraft clears it with `"Withdrawal failed..."`, `$1000.01` transfer blocked, and `View Statement` opens in all 3 states |
| **Admin** | **UI11** | Valid transitions & illegal transition blocking | `Verify` (`ACC-1002`) & `Appeal` (`ACC-2001`) succeed; `Appeal` on `Closed` `ACC-3001` is blocked with `"Illegal transition blocked"` and `"BLOCKED"` in audit log; captures `ui_admin_illegal_transition_blocked.png` |
| **Admin → Dashboard** | **UI12** | Live cross-page lockout | Admin suspends `ACC-1001` → clicks `(View)` → `dashboard.html` automatically loads as `Suspended` with `Withdraw` & `Transfer` disabled |

**Run only UI Tests:**
```bash
mvn test -Dtest=DashboardUITest
```

---

## 4. Part 3: How the UI Bug List (`docs/4_UI_Bug_List.md`) Complements the Tests

The course rubric requires a **UI Bug List** in **bullet format with screenshots and notes**:
- **Part 1 of `docs/4_UI_Bug_List.md` (`BUG-01`–`BUG-08`)** documents the real defects discovered during our audit of the starter HTML files and the specification mockups (missing dashboard controls, missing login validation/role selection, missing `admin.html`, missing status label in Mockup 1, missing amount/recipient inputs, stray period typo `"View Statement."`, stale notification risk, and spec state-table ambiguity), backed by before-fix screenshots (`bug01_*.png`, `bug02_*.png`).
- **Part 2 of `docs/4_UI_Bug_List.md`** attaches the automated Selenium screenshots proving every defect was fixed and verified in a real browser.

---

## 5. Part 4: What Happens When You Run `mvn test`

When you execute `mvn test` inside `SW-Testing/`:
1. **JaCoCo `prepare-agent`** attaches bytecode coverage instrumentation to the JVM.
2. **Maven Compiler Plugin** compiles all 5 main classes and 8 test classes targeting **Java 17**.
3. **Maven Surefire Plugin** runs JUnit 5 (with `-Dnet.bytebuddy.experimental=true -XX:+EnableDynamicAgentLoading` in `pom.xml` so Mockito works cleanly on JDK 23):
   - `BankingIntegrationTest`: **15 tests** (6 mocked + 9 end-to-end)
   - `CreditScoreServiceTest`: **8 tests** (TDD suite from `main`)
   - `DashboardUITest`: **12 tests** (Selenium headless browser)
   - **Total: 35 tests, 0 failures, 0 errors**
4. **JaCoCo `report`** generates the HTML coverage report at `target/site/jacoco/index.html`.

---

## 6. Quick Q&A Cheat Sheet (For Your Presentation / Instructor Questions)

- **Q: Why do we need BOTH mocked tests (`IT01–IT06`) and real end-to-end tests (`IT07–IT15`) in `BankingIntegrationTest`?**  
  **A:** Mocked tests verify `ClientController`'s collaboration contract in isolation (e.g., checking that it passes the `$1000.0` transfer limit and maps `true`/`false` to exact messages even if `AccountService` isn't backed by a real DB). End-to-end tests verify that the real `ClientController`, `AccountService`, and `Account` actually move balances, block invalid states, and preserve money on failed transfers.

- **Q: What does Mockito's `verify(...)` prove that `assertEquals(...)` doesn't?**  
  **A:** `assertEquals(...)` only checks the final return value. `verify(mockAccountService, times(1)).processDeposit("ACC-1001", 250.0)` proves the controller actually invoked the collaborator with the exact expected parameters and call count (not hardcoded or called twice).

- **Q: How does Selenium test our HTML pages without starting a backend web server?**  
  **A:** `DashboardUITest` resolves `src/main/resources/gui/*.html` to absolute `file://` URIs and passes query parameters (like `?status=Suspended&balance=1000`) to test every state deterministically in headless Chrome/Edge, while `admin.html` and `dashboard.html` share state via browser `localStorage`.

- **Q: Why check button locking in UI testing (`!isEnabled()`) if `Account.java` already blocks illegal operations in Java?**  
  **A:** Defense in depth and usability. Backend checks protect data integrity even if someone bypasses the UI, while UI locking prevents users from attempting illegal actions (like withdrawing while `Suspended`) and clearly communicates their account status visually.

- **Q: How does suspending an account in `admin.html` affect `dashboard.html` in `UI12`?**  
  **A:** When the admin clicks `Suspend` on `ACC-1001`, `admin.html` validates the transition (`Verified → Suspended`), updates the account object, and saves the map to `localStorage` under `"bankingSystemAccounts"`. When the test navigates to `dashboard.html?account=ACC-1001`, `dashboard.html` reads `"bankingSystemAccounts"` from `localStorage` and immediately renders the Orange `Suspended` badge with `Withdraw` and `Transfer` disabled.
