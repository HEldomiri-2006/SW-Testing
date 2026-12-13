# Line-by-Line Code Explanation: `DashboardUITest.java`

**Source File:** `src/test/java/com/bank/ui/DashboardUITest.java`  
**Role in the System:** Automated **Selenium WebDriver + JUnit 5 UI Test Suite** fulfilling Section C (UI Testing — 15% of the grade) and all 3 operational pages from `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx` (`login.html`, `dashboard.html`, `admin.html`).

---

## How Selenium Works Here (Plain English)
- For each `@Test` method, `@BeforeEach` launches a fresh **headless Chrome** browser (invisible in the background so tests run fast and clean), with an automatic fallback to **headless Edge** if Chrome isn't available.
- Selenium opens our local HTML files using `file://` URLs (no web server needed!).
- It finds inputs and buttons by their HTML `id` (`By.id(...)`), types text (`sendKeys`), clicks buttons (`click`), checks button states (`isEnabled`), checks text/colors (`getText`, `getAttribute("class")`), and saves PNG screenshots (`TakesScreenshot`).
- After each test finishes (whether it passes or fails), `@AfterEach` calls `driver.quit()` so no background Chrome process is left running on your PC.

---

## Line-by-Line Breakdown

### Setup, Teardown & Helpers (Lines 1–71)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **1–26** | Package & imports | Imports JUnit 5 annotations (`@BeforeEach`, `@AfterEach`, `@Test`, `@DisplayName`), Selenium WebDriver classes (`WebDriver`, `WebElement`, `By`, `ChromeDriver`, `EdgeDriver`, `WebDriverWait`, `TakesScreenshot`), and Java file I/O utilities for saving PNGs. |
| **28–32** | `class DashboardUITest`, `driver`, `wait` | Declares the browser driver instance and an explicit wait timer (`WebDriverWait`) for reliable page redirects. |
| **34–47** | `@BeforeEach void setUp()` | Launches headless Chrome (`--headless=new`, `--window-size=1280,900`, `--disable-gpu`); falls back to headless Edge if Chrome cannot start. Sets a 3-second implicit element lookup wait and a 5-second explicit `WebDriverWait`. |
| **49–54** | `@AfterEach void tearDown()` | Always closes the browser window and terminates ChromeDriver/EdgeDriver cleanly after every test. |
| **56–60** | `private String guiUrl(String fileWithQuery)` | Converts a short relative filename like `"dashboard.html?status=Suspended&balance=1000"` into a full OS-independent `file:///...` URL pointing to `src/main/resources/gui/`. |
| **62–71** | `private void captureScreenshot(String fileName)` | Casts `driver` to `TakesScreenshot`, captures a PNG of the live browser viewport, and copies it into `docs/ui_screenshots/` as visual evidence for our report and slides. |

---

### Page 1: Login & Role Selection Tests (Lines 77–164)
| Line(s) | Test ID & Method | Plain-English Explanation |
| :--- | :--- | :--- |
| **77–101** | **UI01:** `ui01_loginClientIdValidation` | Opens `login.html`:<br>1. Leaves `#client-id` blank, fills password & selects `Client`, clicks Login → asserts `#login-error` displays `"Client ID cannot be blank."`.<br>2. Enters invalid format `"12345"` → asserts `"Invalid format. Expected format: ACC-XXXX."` and confirms browser stays on `login.html`.<br>3. Saves `docs/ui_screenshots/ui_login_validation.png`. |
| **103–132** | **UI02:** `ui02_loginPasswordValidation` | Enters valid Client ID `ACC-1001` and selects `Client`, then checks all 3 Password/PIN rules:<br>1. `"123"` (< 4 chars) → `"Password must be at least 4 characters long."`<br>2. `"123456789"` (> 8 chars) → `"Password cannot exceed 8 characters."`<br>3. `"ab@12"` (special character `@`) → `"Password must contain alphanumeric characters only."` |
| **134–164** | **UI03:** `ui03_loginRoleValidationAndRouting` | 1. Submits valid Client ID + password with **no role** selected → asserts `"Please select a user role."`.<br>2. Selects `Client` (`#role-client`) and clicks Login → waits until URL contains `"dashboard.html"`.<br>3. Re-opens `login.html`, selects `Administrator` (`#role-admin`), clicks Login → waits until URL contains `"admin.html"`. |

---

### Page 2: Client Account Dashboard Tests (Lines 170–343)
| Line(s) | Test ID & Method | Plain-English Explanation |
| :--- | :--- | :--- |
| **170–193** | **UI04:** `ui04_dashboardSummaryAndStatusColors` | Loads `dashboard.html` in all 3 states and verifies:<br>- Summary fields (`#client-name` = `"John Doe"`, `#account-number` = `"ACC-1001"`, `#account-balance` = `"$1,000.00"`).<br>- Status label text + dynamic color CSS class: `Verified` → `status-verified` (Green), `Suspended` → `status-suspended` (Orange), `Closed` → `status-closed` (Red). |
| **195–215** | **UI05:** `ui05_verifiedStateButtonsAndDepositFlow` | Loads `Verified` account (`$1,000`): asserts all 4 buttons `isEnabled() == true`, types `"200"` into `#amount-input`, clicks `#deposit-btn`, and verifies balance becomes `"$1,200.00"` and notification says `"Deposit successful"`. |
| **217–240** | **UI06:** `ui06_verifiedWithdrawAndTransferFlow` | On `Verified` account (`$1,000`): withdraws `"150"` → verifies `"$850.00"` & `"Withdrawal successful"`; transfers `"100"` to `"ACC-1002"` → verifies `"$750.00"` & `"Transfer successful"`. |
| **242–253** | **UI07:** `ui07_suspendedStateDisablesWithdrawAndTransfer` | Loads `?status=Suspended&balance=1000`: asserts status is `"Suspended"`, `assertFalse(withdrawBtn.isEnabled())`, `assertFalse(transferBtn.isEnabled())`, and `assertTrue(statementBtn.isEnabled())`. Captures `ui_dashboard_suspended.png`. |
| **255–267** | **UI08:** `ui08_closedStateDisablesAllTransactionButtons` | Loads `?status=Closed&balance=1000`: asserts `Deposit`, `Withdraw`, and `Transfer` are all disabled (`isEnabled() == false`) while `View Statement` remains enabled. Captures `ui_dashboard_closed.png`. |
| **269–303** | **UI09:** `ui09_invalidInputValidationErrors` | Tests 4 invalid amount inputs (`""`, `"abc"`, `"0"`, `"-50"`) on `Verified` dashboard: asserts the exact inline error appears in `#notification-box` and balance remains untouched at `"$1,000.00"`. |
| **305–343** | **UI10:** `ui10_overdraftTransferLimitNotificationResetAndStatements` | 1. Deposits `"100"` (`"Deposit successful"`, `$1,600.00`).<br>2. Attempts overdraft withdrawal `"99999"` → proves stale `"Deposit successful"` is cleared and replaced by `"Withdrawal failed..."`.<br>3. Attempts transfer `"1000.01"` → proves the strict `$1,000.00` daily limit rejects it with `"Transfer failed: Check status, balance, or transfer limit ($1000.0)"`.<br>4. Loops through `Verified`, `Suspended`, and `Closed` states to prove clicking `#statement-btn` reveals `#statement-panel` in every state. |

---

### Page 3: Admin Workflow & Live Dashboard Lockout Tests (Lines 349–396)
| Line(s) | Test ID & Method | Plain-English Explanation |
| :--- | :--- | :--- |
| **349–372** | **UI11:** `ui11_adminStateTransitionsAndIllegalTransitionBlocking` | Opens `admin.html` and clicks `#reset-data-btn`:<br>1. Clicks `Verify` on `Unverified` `ACC-1002` → status becomes `"Verified"` (Green).<br>2. Clicks `Appeal` on `Suspended` `ACC-2001` → status becomes `"Verified"`.<br>3. Clicks `Appeal` on `Closed` `ACC-3001` → asserts illegal transition is **blocked**, status remains `"Closed"`, `#admin-notification` contains `"Illegal transition blocked"`, and `#audit-log` records `"BLOCKED"`. Captures `ui_admin_illegal_transition_blocked.png`. |
| **374–395** | **UI12:** `ui12_adminSuspendImmediatelyLocksClientDashboard` | End-to-end Admin-to-Client browser test:<br>1. Opens `admin.html`, clicks `Suspend` on `ACC-1001` → verifies table badge immediately flips from `Verified` to `Suspended` (Orange).<br>2. Clicks `#open-dashboard-ACC-1001` (`(View)` link) to open `dashboard.html?account=ACC-1001`.<br>3. Verifies `dashboard.html` reflects `"Suspended"` and automatically locks out `Withdraw` and `Transfer` while keeping `View Statement` enabled! |
