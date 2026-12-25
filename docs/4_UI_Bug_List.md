# UI Bug List (Section C — UI Testing)

> **Format:** Bullet Format with Screenshots and QA Notes (aligned with `term_project_Fall_2026.md` Testing Artifacts Overview and `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx` Section 2).  
> **Prepared by:** Member 5 (UI Testing & Integration Testing)

---

## Part 1: UI & UX Defects Discovered (Starter HTML Files & Specification Mockups)

- **BUG-01: Starter Client Dashboard Missing All Core Controls, Fields, and Notification Box**
  - **Severity:** Critical
  - **Location:** Starter `src/main/resources/gui/dashboard.html` (baseline audit before fix)
  - **Expected:** Client Account Dashboard must display `Client Name`, `Account Number`, formatted `Balance` (`$1,000.00`), color-coded `Status Label` (Green/Orange/Red), amount & target account inputs, four buttons (`Deposit`, `Withdraw`, `Transfer`, `View Statement`), and a `Notification Box`.
  - **Actual:** Page only rendered plain unstyled text (`Account Dashboard`, `Status: Verified`, `Balance: 0.00`) with zero transaction buttons, zero input fields, no client details, no currency formatting, and no notification area.
  - **Screenshot (Before Fix):**  
    ![BUG-01 Starter Dashboard Missing Controls](ui_screenshots/bug01_starter_dashboard_missing_controls.png)
  - **QA / Remediation Notes:** Rebuilt `dashboard.html` with a read-only Account Summary Card, dynamic Green/Orange/Red status badge, full Transaction Panel (`$1,000.00` transfer limit), Notification Box, and Statement Panel, verified by Selenium tests `UI04–UI10`.

- **BUG-02: Starter Login Page Missing Role Selection, Format Validation, Error Display, and Routing**
  - **Severity:** Critical
  - **Location:** Starter `src/main/resources/gui/login.html` (baseline audit before fix)
  - **Expected:** Login page must provide a Client ID field (`ACC-XXXX`, 8 characters), 4–8 character alphanumeric Password/PIN field, Role Selection (`Client` / `Administrator`), visible `#login-error` container displaying exact validation strings, and role-based routing (`Client → dashboard.html`, `Administrator → admin.html`).
  - **Actual:** Unstyled single-line form with generic `Username` and `Password` inputs, no Role Selection control, no `#login-error` element, and no JavaScript validation or navigation logic—clicking `Login` simply reloaded the page.
  - **Screenshot (Before Fix):**  
    ![BUG-02 Starter Login Missing Error Handling](ui_screenshots/bug02_starter_login_missing_error_handling.png)
  - **QA / Remediation Notes:** Upgraded `login.html` with full styling, exact Guidelines Section 2 validation messages, and role-based routing, verified by Selenium tests `UI01–UI03`.

- **BUG-03: Missing Third Operational Page (`admin.html`) in Starter Repository**
  - **Severity:** High
  - **Location:** `src/main/resources/gui/` (starter project scaffold)
  - **Expected:** Guidelines Section 2 (Page 2) requires a 3rd operational page (`admin.html`) containing a Client Account Table, per-row lifecycle actions (`Verify`, `Suspend`, `Appeal`, `Close`), State Transition Matrix enforcement, Activity/Audit Log, and real-time dashboard lockout.
  - **Actual:** `admin.html` did not exist anywhere in `src/main/resources/gui/`, preventing Administrator login routing and lifecycle management testing.
  - **QA / Remediation Notes:** Created `src/main/resources/gui/admin.html` with live `localStorage` synchronization to `dashboard.html` and automated Selenium tests `UI11–UI12`.

- **BUG-04: Missing Account Status Label in Specification Mockup 1**
  - **Severity:** High
  - **Location:** `term_project_Fall_2026.md` — Mockup 1 picture text (line 68)
  - **Expected:** The text specification (line 57) explicitly requires a Status Label showing `Verified`, `Suspended`, or `Closed`.
  - **Actual:** Mockup 1 lists `Client Name`, `Account Number`, `Balance`, `Deposit successful`, and the 4 buttons, but omits the `Status Label` completely.
  - **QA / Remediation Notes:** Without a visible status indicator, clients cannot understand why `Withdraw` or `Transfer` buttons are disabled. Fixed in `dashboard.html` with an explicit `#account-status` badge styled dynamically (Green/Orange/Red).

- **BUG-05: Missing Amount & Recipient Input Fields in Both Specification Mockups**
  - **Severity:** Critical
  - **Location:** `term_project_Fall_2026.md` — Mockups 1 & 2 picture text (lines 68 & 90)
  - **Expected:** Dedicated input fields for transaction amount (and destination account number for transfers) alongside `Deposit`, `Withdraw`, and `Transfer`.
  - **Actual:** Both mockups show `Deposit`, `Withdraw`, and `Transfer` buttons with no input fields to specify an amount or target account.
  - **QA / Remediation Notes:** Added `#amount-input` and `#recipient-input` inside the Transaction Panel of `dashboard.html`, enabling full inline validation testing (`""`, `"abc"`, `"0"`, `"-50"`, overdraft, and `$1,000.00` limit).

- **BUG-06: Button Label Typo & Inconsistent Notification Punctuation in Specification Mockup 2**
  - **Severity:** Low (UX Polish)
  - **Location:** `term_project_Fall_2026.md` — Mockup 2 picture text (line 90)
  - **Expected:** Consistent button labels (`Deposit`, `Withdraw`, `Transfer`, `View Statement`) and consistent notification copy (`Deposit successful`).
  - **Actual:** Mockup 2 renders `"View Statement."` with a stray trailing period (unlike the other three buttons) and changes `"Deposit successful"` (line 68) inconsistently to `"Deposit successful."` (line 90).
  - **QA / Remediation Notes:** Standardized label to `"View Statement"` and notification to `"Deposit successful"` across both `ClientController.java` and `dashboard.html`.

- **BUG-07: Risk of Stale Success Notifications Remaining Visible After a Failed Action**
  - **Severity:** Medium (UX Error)
  - **Location:** Client Dashboard Notification Box (`term_project_Fall_2026.md` lines 59, 68, 90)
  - **Expected:** Every transaction click must clear any prior success message and show color-coded feedback (green for success, red for error) for the latest action.
  - **Actual:** Both mockups display a static `"Deposit successful"` banner with no color coding or reset behavior, risking misleading users into believing a subsequent failed overdraft withdrawal succeeded.
  - **QA / Remediation Notes:** Implemented `setNotification(message, type)` in `dashboard.html` to reset classes and text on every click; explicitly verified in Selenium test `UI10`.

- **BUG-08: Cross-Artifact Specification Ambiguity on `Suspended` State Rules & State Diagram**
  - **Severity:** High (Functional / Spec Consistency)
  - **Location:** `term_project_Fall_2026.md` lines 90, 108, and 275 vs. `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx` Pages 1–2
  - **Expected:** Consistent state transition and action-locking rules across code, diagrams, and UI.
  - **Actual:**
    1. `term_project_Fall_2026.md` line 275 labels `Suspended` as `"View only"` under Allowed Actions (listing `Withdraw, Transfer` under Illegal Actions), while `Account.deposit()` (line 108) only blocks `"Closed"`.
    2. Mockup 2 diagram text (line 90) places `Appeal` near `Closed`/`Suspended` rather than strictly `Suspended → Verified`.
  - **QA / Remediation Notes:** Resolved cleanly using Guidelines Section 2 & 3 (`Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`): `Suspended` disables `Withdraw` & `Transfer` in `dashboard.html`, `Closed` disables all transaction buttons, and `admin.html` strictly blocks `Appeal` from `Closed` (verified in `UI07`, `UI08`, and `UI11`).

---

## Part 2: Post-Fix Automated Verification Evidence (Selenium WebDriver Screenshots)

*(Note: The screenshots below are **not bugs** — they are automated verification captures taken by `DashboardUITest.java` in headless Google Chrome proving that all fixes work properly.)*

- **Verification 1 — Login Validation (`UI01`):** Rejects malformed Client ID `"12345"` with the exact required error `"Invalid format. Expected format: ACC-XXXX."`  
  ![UI01 Login Validation Verified](ui_screenshots/ui_login_validation.png)

- **Verification 2 — Suspended Dashboard State (`UI07`):** Displays Orange `Suspended` status badge and disables `Withdraw` and `Transfer` while keeping `View Statement` active.  
  ![UI07 Dashboard Suspended Verified](ui_screenshots/ui_dashboard_suspended.png)

- **Verification 3 — Closed Dashboard State (`UI08`):** Displays Red `Closed` status badge and disables `Deposit`, `Withdraw`, and `Transfer` while keeping `View Statement` active.  
  ![UI08 Dashboard Closed Verified](ui_screenshots/ui_dashboard_closed.png)

- **Verification 4 — Admin Illegal Transition Blocked (`UI11`):** Blocks an administrator from applying `Appeal` to `Closed` account `ACC-3001`, displays a red alert banner, keeps status `Closed`, and records `BLOCKED` in the Activity / Audit Log.  
  ![UI11 Admin Illegal Transition Blocked](ui_screenshots/ui_admin_illegal_transition_blocked.png)
