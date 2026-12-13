# Member 5 Presentation Slides Handoff (For Member 6)

> **Role:** Member 5 — UI Testing (Section C) & Integration Testing  
> **Key Headline Metric:** **27 / 27 Automated Tests Passing (100% Pass Rate)** — **12 Selenium WebDriver UI Tests** + **15 JUnit 5 & Mockito Integration Tests**

---

## Slide 1: UI Testing (Section C) — 3 Operational Pages & Selenium Automation

### Bullet Points for Slide
- **Designed, Implemented & Automated All 3 Required Operational Pages:**
  1. **Login & Role Selection (`login.html`):** Enforces `ACC-XXXX` Client ID format, 4–8 alphanumeric Password/PIN rules, exact official error strings, and role routing (`Client → dashboard.html`, `Administrator → admin.html`).
  2. **Client Account Dashboard (`dashboard.html`):** Read-only Account Summary Card, dynamic **Green / Orange / Red** status badges, `$1,000.00` daily transfer limit, inline input validation, notification reset, and state-based button locking (`Suspended` disables Withdraw/Transfer; `Closed` disables all transactions).
  3. **Admin Approval Workflow (`admin.html`):** Client Account Table, lifecycle buttons (`Verify`, `Suspend`, `Appeal`, `Close`), State Transition Matrix enforcement, timestamped Audit Log, and **real-time lockout** synced to `dashboard.html`.
- **Automated Execution:** **12 / 12 headless Chrome Selenium WebDriver tests passed (`UI01–UI12`)** alongside a **14-point Manual UI/UX Checklist**.

### Recommended Visuals to Paste on Slide 1
- `docs/ui_screenshots/ui_login_validation.png` (exact validation error on Login)
- `docs/ui_screenshots/ui_dashboard_suspended.png` (Orange `Suspended` badge + disabled buttons)
- `docs/ui_screenshots/ui_admin_illegal_transition_blocked.png` (Admin blocking illegal `Closed → Appeal` + Audit Log)

### Speaker Notes
> "For Section C UI Testing, we audited the starter HTML and specification mockups, then built and automated all three required operational pages using Selenium WebDriver in headless Chrome. Every test case—from exact login validation messages and role routing to color-coded status badges, disabled buttons in Suspended and Closed states, and live Admin-to-Client account lockout—passed 12 out of 12."

---

## Slide 2: UI Bug List — Real Defects Caught & Verified Fixes

### Bullet Points for Slide
- **8 Real UI/UX & Spec Defects Logged in Bullet Format (`docs/4_UI_Bug_List.md`):**
  - **BUG-01 & BUG-02 (Critical — Starter HTML):** Starter `dashboard.html` missed Client Name, Account Number, all 4 transaction buttons, inputs, and Notification Box; starter `login.html` lacked Role Selection, error display, and redirect.
  - **BUG-03 (High):** Missing 3rd required operational page (`admin.html`) in the starter repo.
  - **BUG-04 & BUG-05 (Spec Mockups):** Missing Status Label in Mockup 1 and missing Amount/Recipient input fields in both mockups.
  - **BUG-06 & BUG-07 (UX):** Typo `"View Statement."` (stray period), inconsistent `"Deposit successful."`, and stale notification risk after failed actions.
  - **BUG-08 (Spec Consistency):** Ambiguous `"View only"` wording for `Suspended` vs. `Account.deposit()` and diagram placement of `Appeal`.

### Recommended Visuals to Paste on Slide 2 (Before vs. After)
- **Before (Bug):** `docs/ui_screenshots/bug01_starter_dashboard_missing_controls.png`
- **After (Fixed & Verified):** `docs/ui_screenshots/ui_dashboard_closed.png`

### Speaker Notes
> "Here is a direct before-and-after comparison from our UI Bug List. On the left, our baseline screenshot caught that the starter dashboard was missing all required controls and formatting. We logged 8 total UI/UX and spec defects in bullet format with screenshots and verified every fix automatically with Selenium."

---

## Slide 3: Integration Testing — Layered Architecture, Mockito & E2E Results

### Architecture Flow Diagram (Paste as Mermaid or SmartArt)
```mermaid
flowchart LR
    GUI["GUI Inputs<br/>(login / dashboard / admin)"] --> CTRL["ClientController<br/>(Input Validation + $1,000 Limit)"]
    CTRL --> SVC["AccountService<br/>(Deposit / Withdraw / Transfer)"]
    SVC --> ACC["Account<br/>(Balance & Lifecycle Rules)"]
    SVC --> REPO["AccountRepository<br/>(Database Save / Lookup)"]
```

### Bullet Points for Slide
- **15 / 15 Automated Integration Tests Passed (`BankingIntegrationTest.java`):**
  - **Group A — Mocked Collaboration (`IT01–IT06`, Mockito + JUnit 5):**
    - Verified controller-to-service delegation (`verify(..., times(1))`) and exact GUI response strings (`"Deposit successful"`).
    - Proved invalid GUI inputs (`""`, `"abc"`, `"-50"`) are rejected at `ClientController` via `verifyNoInteractions(accountService)`.
    - Mocked `AccountRepository` (`IT06`) to prove database `save()` executes on valid deposits and **never** executes on failed transactions (`verify(..., never()).save(...)`).
  - **Group B — Real End-to-End Flows (`IT07–IT15`, Real Objects):**
    - Verified real balance updates, overdraft prevention, `Suspended`/`Closed` blocking, safe blocked transfers to `Closed` accounts (zero funds lost), **strict `$1,000.00` transfer limit boundary** (`$1,000.00` pass vs. `$1,000.01` fail), and full `Unverified → Verified → Suspended → Appeal → Closed` lifecycle.

### Speaker Notes
> "For Integration Testing, we tested the full chain from GUI inputs through ClientController and AccountService down to Account and AccountRepository. We combined 6 Mockito tests—proving invalid inputs never reach the service and failed transactions never write to the database—with 9 real end-to-end tests covering transfers, the strict $1,000 transfer limit boundary, and the complete account lifecycle."
