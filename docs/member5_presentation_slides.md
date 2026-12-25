# Member 5 Presentation Slides Handoff (For Member 6)

> **Role:** Member 5 — UI Testing (Section C) & Integration Testing  
> **Key Headline Metric:** **33 Automated UI & Integration Tests** — **12 / 12** Selenium WebDriver UI Tests + **21** JUnit 5 Integration Tests with Manual Written Mocks (**16 PASS**, **5 FAIL** exposing real defects in untouched original `Account.java`)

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

## Slide 3: Integration Testing — Sandwich Strategy, Manual Mocks & Real Bug Discovery

### Architecture Flow Diagram (Paste as Mermaid or SmartArt)
```mermaid
flowchart LR
    GUI["JUnit Driver / GUI<br/>(login / dashboard / admin)"] --> CTRL["ClientController<br/>($1,000 Transfer Limit + Messages)"]
    CTRL --> SVC["AccountService<br/>(In-Memory Account Store)"]
    SVC --> ACC["Account<br/>(Balance & Lifecycle Rules)"]
```

### Bullet Points for Slide
- **21 Automated Integration Tests (`BankingIntegrationTest.java` — Plain JUnit 5 + Manual Written Mocks):**
  - **Step 1 — Storage & Lookup Foundation (`INT-01–INT-02`):** Verified `AccountService` registration, lookup, `null` safety, and duplicate-ID risk.
  - **Step 2 — Top-Down Manual Mocks (`INT-03–INT-06`):** Wrote `MockAccountService` & `MockAccount` subclasses to stub return values and record exact call counts & arguments (proving `$1000.0` limit delegation and exact response strings without Mockito).
  - **Steps 3–4 — Real End-to-End Flows (`INT-07–INT-18`, `INT-21–INT-23`):** Verified balances, overdrafts, `Closed` & `Suspended` blocks, `$1,000.00` transfer boundary, full lifecycle, **and exposed 5 real bugs in untouched original `Account.java`** (`INT-13` Unverified, `INT-17` self-transfer, `INT-21` Suspended deposit, `INT-22` Suspended target transfer, `INT-23` `NaN`/`Infinity`).

### Speaker Notes
> "For Integration Testing, we followed a Sandwich strategy combining Bottom-Up foundation checks, Top-Down manual written mocks (`MockAccountService` and `MockAccount`) that record call counts and arguments, and full real end-to-end tests across ClientController, AccountService, and Account. Keeping the original Account.java untouched allowed 5 integration tests to fail intentionally and prove 5 concrete defects in the System Under Test."
