# Member 5 Step-by-Step Guide: UI Testing (Section C) & Integration Testing

> **Source Reference:** Aligned directly with the official project specification in `term_project_Fall_2026.pdf` (CSE341 / CSE338 / CSE225, Fall 2026 — Dr. Islam El-Maddah) and the Maven project `banking-testing-project/`.

---

## 1. Your Exact Scope & Grading Alignment

From `term_project_Fall_2026.pdf` (Pages 6, 9, 11, 12):

- **Direct Grade Weight:** **UI Testing — 15%** (plus Integration Testing & strong contribution to **Documentation & Creativity — 15%**).
- **Official Section C Deliverables (Page 9):**
  - Analyze GUI files / mockups for:
    - **Input validation** (and input validation errors displayed)
    - **UX errors**
    - **Proper rendering of status label** (`Verified`, `Suspended`, `Closed`)
    - **Buttons disabled based on state** (e.g., `Transfer` and `Withdraw` disabled when `Suspended`; transaction buttons disabled when `Closed`)
  - Create **functional tests** using **Selenium WebDriver** (e.g., `assertTrue(button.isEnabled())` / `assertFalse(...)`) **and/or manual checklists**.
- **Official Integration Testing Deliverables (Pages 1 & 9):**
  - Simulate user flow from **GUI → `ClientController` → `AccountService` / `Account` methods** (and mocked database/services where needed):
    - *Deposit clicked → controller validates → calls `Account.deposit()`*
    - *Mock services where needed* (using Mockito)
    - *Test response messages on GUI (e.g., `"Deposit successful"`)*
- **Official Documentation Artifacts You Own or Contribute To (Page 11):**
  1. **UI Bug List** *(Bullet Format — screenshots + notes on UI/UX issues)* → `docs/4_UI_Bug_List.md`
  2. **Test Case Document Tables** *(Structured Tables — inputs & expected outputs)* for UI & Integration tests
  3. **Final Presentation Slides** *(1–2 slides summarizing UI findings, screenshots, and Integration test results)*

### Files You Own in `banking-testing-project/`

| File | Responsibility |
| :--- | :--- |
| `src/main/java/com/bank/AccountService.java` | Service layer handling account lookup, deposit, withdraw, transfer, and database/repository calls |
| `src/main/java/com/bank/ClientController.java` | Controller validating GUI inputs, invoking `AccountService`/`Account`, and returning GUI notification messages |
| `src/main/resources/gui/login.html` | Login page matching the Banking System GUI |
| `src/main/resources/gui/dashboard.html` | Client Account Dashboard matching the PDF spec (Pages 2–3) |
| `src/test/java/com/bank/integration/BankingIntegrationTest.java` | Mockito + end-to-end integration tests |
| `src/test/java/com/bank/ui/DashboardUITest.java` | Selenium WebDriver automated UI tests |
| `docs/4_UI_Bug_List.md` | Bullet-format UI Bug List with screenshots and notes |
| `docs/ui_screenshots/` | PNG screenshots for every bug in your UI Bug List |

> **Team Coordination Rule:** Do **not** alter method signatures or core logic in `src/main/java/com/bank/Account.java` without agreeing with Members 1–4. The exact `Account.java` from Pages 4–5 of the PDF is tested directly by Black-Box, White-Box, Mutation, and State tests.

---

## 2. Phase 1: Setup & Project Verification

1. **Pull the repo and create your feature branch:**
   ```bash
   git pull origin main
   git checkout -b feature/ui-and-integration-testing
   ```
2. **Open `banking-testing-project` in IntelliJ IDEA** (or VS Code with Java + Maven extensions) using **Java 17**.
3. **Verify the starter build compiles cleanly:**
   ```bash
   mvn test-compile
   ```
   - `pom.xml` already includes **JUnit 5** (`junit-jupiter`), **Mockito** (`mockito-core` & `mockito-junit-jupiter`), **Selenium WebDriver** (`selenium-java` 4.19+, which auto-manages ChromeDriver/EdgeDriver via Selenium Manager), **Surefire**, and **JaCoCo**.

---

## 3. Phase 2: Analyze the Provided PDF GUI Mockups First (Critical!)

Before writing code, inspect **Pages 2 and 3** of `term_project_Fall_2026.pdf`. The PDF gives both a **Text Description** of the Client Dashboard GUI and **two GUI mockup screenshots** that already contain real UI/UX defects you should capture in your UI Bug List!

### Required Client Dashboard Elements (PDF Page 2)
- **Text fields:** `Client Name` (`John Doe`), `Account Number` (`123456789`), `Balance` (`$1,000.00`)
- **Buttons:** `Deposit`, `Withdraw`, `Transfer`, `View Statement`
- **Status Label:** shows `Verified`, `Suspended`, `Closed`
- **Notification box:** shows success/failure messages (e.g., `"Deposit successful"`)

### Concrete UI / UX Defects Already Visible in the PDF Mockups (Pages 2–3)
Inspect these and crop screenshots directly from Pages 2–3 of `term_project_Fall_2026.pdf` (plus screenshots from your HTML pages) to document in `docs/4_UI_Bug_List.md`:

1. **Missing Status Label (Page 2 Mockup):** Page 2's spec requires a Status Label showing `Verified`, `Suspended`, or `Closed`, but the mockup on Page 2 completely omits it.
2. **Missing Amount & Transfer Recipient Input Fields (Pages 2 & 3 Mockups):** The screen provides `Deposit`, `Withdraw`, and `Transfer` buttons, yet has **no input field** to type a transaction amount or a destination account number.
3. **Editable-Looking Read-Only Fields (Pages 2 & 3 Mockups):** `Client Name`, `Account Number`, and (on Page 3) `Balance` (`$1,000.00`) appear inside editable text inputs instead of read-only labels, misleading users into thinking they can type their own balance.
4. **Inconsistent Field Formatting Across Screens (Page 2 vs. Page 3):** On Page 2, `Balance` is plain text and the Notification box is *above* the buttons; on Page 3, `Balance` is inside an input box and the Notification box moves to the *bottom*.
5. **Button Label Typo / Stray Punctuation (Page 3 Mockup):** The button reads `"View Statement."` with an unnecessary trailing period (none of the other buttons have periods), and the message changes inconsistently from `"Deposit successful"` (Page 2) to `"Deposit successful."` (Page 3).
6. **Poor Button State Visual Affordance (Page 3 Mockup):** Even though the Status Label shows `Verified`, all four buttons (`Deposit`, `Withdraw`, `Transfer`, `View Statement.`) are shaded grey so they look disabled.
7. **Unclear Status Label & Notification Box Styling (Pages 2 & 3 Mockups):** `Verified` appears as unstyled grey text with no `"Status:"` prefix or badge; `"Deposit successful"` has no success/error color coding or dismiss/reset behavior (risking stale success messages remaining visible after a later failed action).
8. **Cross-Artifact Consistency Note (Bonus Insight for Documentation & Creativity):** The Page 2 state diagram omits `Suspended` completely (mapping `Violation` directly to `Closed`), and the Page 3 diagram draws `Appeal` from `Closed` to `Suspended`—contradicting the text specification (`Appeal → Verified (from Suspended)`). Noting how this affects UI state-locking rules shows strong QA analysis!

---

## 4. Phase 3: Integration Testing (`GUI → ClientController → AccountService → Account`)

### Step 4.1: Check the Key Edge Case in `Account.java` (PDF Page 4)

Look closely at `Account.withdraw(double amount)` from Page 4 of `term_project_Fall_2026.pdf`:

```java
public boolean withdraw(double amount) {
    if (status.equals("Closed") || status.equals("Suspended")) return false;
    if (amount > balance) return false;
    balance -= amount;
    return true;
}
```

**Notice the hidden danger:**
1. `Account.withdraw()` does **not** check `amount <= 0`! If `ClientController` fails to validate negative amounts before calling `Account.withdraw(-100)`, `balance -= (-100)` will **increase** the balance!
2. `Account.deposit()` only checks `status.equals("Closed")`, whereas the State Table (Page 8) says `Suspended` is **"View only"**.

This makes **`ClientController` input validation** and **Controller ↔ Service ↔ Account integration testing** genuinely important—not just boilerplate!

### Step 4.2: Implement `AccountService.java`

Implement `src/main/java/com/bank/AccountService.java` so it models the architecture described on Page 1 (*"controller calls service, database updates"*):

- Create a lightweight dependency interface (can be nested or package-private in `com.bank`, e.g., `AccountRepository` or `NotificationService`) so you can **mock external layers with Mockito** in `BankingIntegrationTest`.
- Core `AccountService` operations:
  - `Account findAccount(String accountNumber)` (or in-memory `Map<String, Account>` / repository lookup)
  - `boolean deposit(String accountNumber, double amount)` → looks up `Account`, calls `account.deposit(amount)`, saves/updates if repository is present
  - `boolean withdraw(String accountNumber, double amount)` → looks up `Account`, calls `account.withdraw(amount)`, saves/updates
  - `boolean transfer(String fromAccountNumber, String toAccountNumber, double amount)` → validates distinct existing accounts and `amount > 0`, withdraws from source, deposits into destination (rolling back source if destination deposit fails, e.g., destination is `Closed`)

### Step 4.3: Implement `ClientController.java`

Implement `src/main/java/com/bank/ClientController.java` with constructor injection (`public ClientController(AccountService accountService)`) and GUI-oriented handler methods that return the exact notification text displayed on the dashboard:

- `String handleDeposit(String accountNumber, String rawAmount)`
- `String handleWithdraw(String accountNumber, String rawAmount)`
- `String handleTransfer(String fromAccountNumber, String toAccountNumber, String rawAmount)`
- `String getAccountStatus(String accountNumber)` / `double getAccountBalance(String accountNumber)`

Validation & response message rules inside `ClientController`:
1. Blank/null amount (`""`, `"   "`, `null`) → return `"Error: Amount is required"` (do **not** call `AccountService`).
2. Non-numeric input (`"abc"`) → catch `NumberFormatException` and return `"Error: Invalid numeric amount"` (do **not** call `AccountService`).
3. Zero or negative amount (`<= 0`) → return `"Error: Amount must be greater than zero"` (prevents the `Account.withdraw(-100)` bug!).
4. Unknown account → return `"Error: Account not found"`.
5. Delegate to `AccountService` and return exact GUI messages:
   - Deposit succeeds → `"Deposit successful"` (exact string from PDF Page 2 & Page 9!)
   - Deposit fails (e.g., `Closed`) → `"Deposit failed: Account is closed"`
   - Withdraw succeeds → `"Withdrawal successful"`
   - Withdraw fails (`Closed` / `Suspended` / overdraft) → clear reason (e.g., `"Withdrawal failed: Account is suspended"`, `"Withdrawal failed: Insufficient funds"`, `"Withdrawal failed: Account is closed"`)
   - Transfer succeeds → `"Transfer successful"`
   - Transfer fails → clear error message

### Step 4.4: Write Integration Tests in `BankingIntegrationTest.java`

Implement `src/test/java/com/bank/integration/BankingIntegrationTest.java` covering **both** mocked service collaboration (Mockito) and real end-to-end execution:

#### Group A — Mocked Integration Tests (Mockito: `@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`)
| Test ID | Scenario | Expected Verification |
| :--- | :--- | :--- |
| **IT01** | Deposit clicked with `"250.00"` on valid account | `accountService.deposit("123456789", 250.0)` invoked once; returns `"Deposit successful"` |
| **IT02** | Deposit clicked with invalid text `"abc"` | Returns `"Error: Invalid numeric amount"`; `verifyNoInteractions(accountService)` |
| **IT03** | Withdraw clicked with empty string `""` | Returns `"Error: Amount is required"`; `verifyNoInteractions(accountService)` |
| **IT04** | Withdraw clicked with negative amount `"-50"` | Returns `"Error: Amount must be greater than zero"`; `verifyNoInteractions(accountService)` (protects `Account.withdraw`) |
| **IT05** | Mocked `AccountService` returns `false` on `withdraw` (suspended/overdraft) | Controller returns failure message (never `"Withdrawal successful"`) |

#### Group B — End-to-End Integration Tests (Real `ClientController` → Real `AccountService` → Real `Account`)
| Test ID | Scenario | Expected Verification |
| :--- | :--- | :--- |
| **IT06** | `Verified` account (`$1,000.00`) + deposit `"200"` | Returns `"Deposit successful"`, `Account.getBalance()` == `1200.0` |
| **IT07** | `Verified` account (`$1,000.00`) + withdraw `"50"` | Returns `"Withdrawal successful"`, `Account.getBalance()` == `950.0` |
| **IT08** | `Verified` account (`$1,000.00`) + overdraft withdraw `"1500"` | Returns failure message, `Account.getBalance()` remains `1000.0` |
| **IT09** | `Suspended` account + withdraw `"50"` | Calls `Account.withdraw()`, returns `false` → failure message, balance unchanged |
| **IT10** | `Closed` account + deposit `"100"` & withdraw `"50"` | Both blocked, failure messages returned, balance unchanged |
| **IT11** | Transfer `"300"` from `Verified` (`1000`) to `Verified` (`500`) | Returns `"Transfer successful"`, balances become `700.0` and `800.0` |
| **IT12** | Transfer `"300"` from `Verified` (`1000`) to `Closed` (`500`) | Transfer fails; rollback keeps source at `1000.0` and destination at `500.0` |
| **IT13** | Lifecycle integration: `Verified` → `Suspended` (withdraw fails) → `Appeal`/`Verified` (withdraw succeeds) → `Closed` (deposit & withdraw fail) | Matches all state transitions end-to-end |

### Step 4.5: Run Integration Tests

```bash
mvn test -Dtest=BankingIntegrationTest
```

---

## 5. Phase 4: Build/Finalize the HTML GUI & Run Automated Selenium Tests (Section C)

### Step 5.1: Update `login.html` and `dashboard.html`

Update the starter files in `src/main/resources/gui/` so they faithfully implement the **Client Account Dashboard** specification from Page 2 of `term_project_Fall_2026.pdf` (with clean IDs for Selenium):

- **`src/main/resources/gui/login.html`:**
  - Inputs: `#username`, `#password`
  - Button: `#login-btn`
  - Error display: `#login-error`
  - JS behavior: Rejects empty or invalid credentials with a visible error in `#login-error`; valid login redirects to `dashboard.html`.
- **`src/main/resources/gui/dashboard.html`:**
  - Read-only client info matching Page 2:
    - `#client-name` (default: `John Doe`)
    - `#account-number` (default: `123456789`)
    - `#account-balance` (formatted e.g. `$1,000.00` or `1000.00`)
    - `#account-status` (`Verified`, `Suspended`, or `Closed`)
  - Transaction inputs:
    - `#amount-input` (amount for deposit/withdraw/transfer)
    - `#recipient-input` (recipient account number for transfer)
  - Buttons matching Page 2:
    - `#deposit-btn` (`Deposit`)
    - `#withdraw-btn` (`Withdraw`)
    - `#transfer-btn` (`Transfer`)
    - `#statement-btn` (`View Statement`)
  - Notification box:
    - `#notification-box` (updates on every action, e.g. `"Deposit successful"`, or clear validation/state error message—never leaving stale success text behind!)
  - State initialization hook via URL query parameters (e.g., `dashboard.html?status=Suspended&balance=1000`) so Selenium can deterministically test `Verified`, `Suspended`, and `Closed` states:
    - `Verified`: `Deposit`, `Withdraw`, `Transfer`, `View Statement` all **enabled**
    - `Suspended`: `Withdraw` and `Transfer` **disabled** (`disabled = true`), `View Statement` **enabled**
    - `Closed`: `Deposit`, `Withdraw`, and `Transfer` **disabled**, `View Statement` **enabled**

### Step 5.2: Implement Selenium Tests in `DashboardUITest.java`

Use headless Chrome (or Edge) in `src/test/java/com/bank/ui/DashboardUITest.java`, loading your local HTML files directly via `file://` URLs:

```java
private String guiUrl(String fileWithQuery) {
    String[] parts = fileWithQuery.split("\\?", 2);
    String base = Path.of("src/main/resources/gui/" + parts[0]).toAbsolutePath().toUri().toString();
    return parts.length > 1 ? base + "?" + parts[1] : base;
}
```

Implement these automated UI test cases (matching PDF Pages 2, 6, 8, 9):

| Test ID | Test Method | Assertions |
| :--- | :--- | :--- |
| **UI01** | `testLoginPageValidation` | Empty/invalid login displays `#login-error` and stays on `login.html`; valid login navigates to `dashboard.html` |
| **UI02** | `testClientInfoAndStatusLabelRendering` | `#client-name` = `"John Doe"`, `#account-number` = `"123456789"`, `#account-status` renders `"Verified"`, `"Suspended"`, and `"Closed"` accurately |
| **UI03** | `testVerifiedStateButtonsAndDepositFlow` | All buttons enabled (`assertTrue(btn.isEnabled())`); depositing `200` updates `#account-balance` to `$1,200.00` and `#notification-box` displays `"Deposit successful"` |
| **UI04** | `testSuspendedStateDisablesWithdrawAndTransfer` | Load `?status=Suspended&balance=1000`; `assertFalse(withdrawBtn.isEnabled())`, `assertFalse(transferBtn.isEnabled())`, `assertTrue(statementBtn.isEnabled())` |
| **UI05** | `testClosedStateDisablesAllTransactionButtons` | Load `?status=Closed&balance=1000`; `assertFalse(depositBtn.isEnabled())`, `assertFalse(withdrawBtn.isEnabled())`, `assertFalse(transferBtn.isEnabled())`, `assertTrue(statementBtn.isEnabled())` |
| **UI06** | `testInvalidInputValidationErrors` | Entering `"abc"`, `""`, `"-50"`, or `"0"` shows a clear validation error in `#notification-box` and leaves `#account-balance` unchanged |
| **UI07** | `testOverdraftErrorAndNotificationReset` | Perform a valid deposit (`"Deposit successful"`), then attempt an overdraft withdrawal (`"99999"`) → `#notification-box` clears `"Deposit successful"` and shows an insufficient-funds error |
| **UI08** | `testViewStatementAvailableInAllStates` | Clicking `#statement-btn` works in `Verified`, `Suspended`, and `Closed` states |

> **Remember:** Always call `if (driver != null) driver.quit();` inside `@AfterEach` so browser processes close cleanly after every test.

### Step 5.3: Run Selenium UI Tests

```bash
mvn test -Dtest=DashboardUITest
```

---

## 6. Phase 5: Produce Your Required Documentation Artifacts

Per `term_project_Fall_2026.pdf` Page 11 (**Testing Artifacts Overview**):

### Artifact 1: UI Bug List (`docs/4_UI_Bug_List.md`) — **Bullet Format + Screenshots + Notes**

1. Create `banking-testing-project/docs/ui_screenshots/`.
2. Add cropped screenshots of:
   - The defects observed in the provided PDF mockups (Pages 2 & 3 of `term_project_Fall_2026.pdf`).
   - Any additional UI/UX defects caught during your manual/Selenium testing of `login.html` and `dashboard.html`.
   *(Tip: You can capture PNGs from Selenium with `((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE)`.)*
3. Write `banking-testing-project/docs/4_UI_Bug_List.md` in **bullet format** (do **not** use only an empty table—the PDF rubric explicitly requires **Bullet Format** with **screenshots and notes**):

```markdown
# UI Bug List (Section C)

- **BUG-01: Missing Account Status Label on Client Dashboard (PDF Page 2 Mockup)**
  - **Severity:** High
  - **Location:** Client Dashboard (`dashboard.html` / Provided Mockup 1)
  - **Expected:** A visible Status Label displaying `Verified`, `Suspended`, or `Closed`.
  - **Actual:** No status label is rendered anywhere on the dashboard.
  - **Screenshot:** ![BUG-01](ui_screenshots/bug01_missing_status_label.png)
  - **Notes:** Users cannot tell why actions are restricted without a clear status indicator.

- **BUG-02: Missing Transaction Amount & Recipient Input Fields (PDF Pages 2–3 Mockups)**
  - **Severity:** High
  - **Location:** Client Dashboard (`Deposit`, `Withdraw`, `Transfer` controls)
  - **Expected:** Dedicated input fields for transaction amount (and recipient account for transfers).
  - **Actual:** Only `Client Name`, `Account Number`, and `Balance` are displayed; no field exists to enter an amount.
  - **Screenshot:** ![BUG-02](ui_screenshots/bug02_missing_amount_input.png)
  - **Notes:** Blocks executing deposit, withdrawal, and transfer transactions from the dashboard.
```

*(Include all 6–8 documented UI/UX issues with their screenshots and clear remediation notes.)*

### Artifact 2: Structured Test Case Tables (for the Team's Master Test Case Document)

Export or provide structured tables (`Test Case ID | Module/Page | Precondition / State | Input / Action | Expected Output | Actual Output | Status`) for:
- **UI Functional & Checklist Test Cases** (`UI01`–`UI08`)
- **Integration Test Cases** (`IT01`–`IT13`)

### Artifact 3: Slides for the Final Presentation (Hand Over to Member 6)

Prepare **2 concise slides**:
1. **Slide 1 — UI Testing (Section C):** Summary of manual checklist + Selenium WebDriver results (`UI01–UI08`) + 2–3 annotated screenshots from your UI Bug List.
2. **Slide 2 — Integration Testing:** Flow diagram (`GUI → ClientController → AccountService → Account`), how Mockito was used to isolate/verify service calls, and key catch (e.g., `ClientController` blocking negative withdrawals before `Account.withdraw()`).

---

## 7. Phase 6: Final Verification & Submission Checklist

Run the full Maven test suite and verify JaCoCo coverage before merging:

```bash
mvn clean test
```

Open `target/site/jacoco/index.html` to check coverage on `ClientController` and `AccountService`.

### Done Checklist for Member 5
- [ ] Reviewed `term_project_Fall_2026.pdf` Pages 2–3 mockups and logged every real UI/UX defect with screenshots
- [ ] Implemented `AccountService.java` and `ClientController.java` cleanly without altering `Account.java` signatures
- [ ] Implemented `BankingIntegrationTest.java` with both **Mockito** tests (`IT01–IT05`) and **real end-to-end** tests (`IT06–IT13`)
- [ ] Implemented `login.html` and `dashboard.html` matching Page 2's Client Account Dashboard spec (`Client Name`, `Account Number`, `Balance`, `Status Label`, `Notification box`, `Deposit`, `Withdraw`, `Transfer`, `View Statement`)
- [ ] Implemented automated Selenium tests in `DashboardUITest.java` (`UI01–UI08`)
- [ ] Completed `docs/4_UI_Bug_List.md` in **bullet format** with **screenshots** in `docs/ui_screenshots/` and detailed notes
- [ ] Prepared structured UI & Integration test case tables for the team's Master Test Case Document
- [ ] Verified `mvn clean test` passes with zero errors and JaCoCo report generates under `target/site/jacoco/`
- [ ] Delivered 2 summary slides to Member 6 for the Final Presentation
