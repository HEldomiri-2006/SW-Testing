# Line-by-Line Code Explanation: `admin.html`

**Source File:** `src/main/resources/gui/admin.html`  
**Role in the System:** **Page 3 — Admin Approval & Account Management Workflow Page** required by Section 2 (Page 2) of `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`. Lets administrators view client accounts, execute valid lifecycle state transitions (`Verify`, `Suspend`, `Appeal`, `Close`), block illegal transitions (such as appealing a `Closed` account), log every event in an Activity/Audit Log, and sync updates to `dashboard.html` in real time via `localStorage`.

---

## Line-by-Line Breakdown

### CSS Styling (Lines 1–157)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **1–65** | Layout, topbar, `#reset-data-btn`, `.card` CSS | Creates a wider 960px admin dashboard with a top bar ("Reset Demo Data" + "Logout") and two white cards (Client Accounts table + Activity/Audit Log). |
| **66–85** | `#admin-notification`, `.notification-success`, `.notification-error` CSS | Banner above the table showing green confirmation for valid transitions and red alerts when an illegal transition is blocked. |
| **86–140** | Table styling, `.status-badge` colors (Green/Orange/Red/Slate), action button colors, and `.dash-link` | Makes every client row readable with color-coded status pills and clearly labeled lifecycle buttons (`Verify`, `Suspend`, `Appeal`, `Close`) plus a `(View)` link straight to that client's `dashboard.html`. |
| **141–155** | `#audit-log` & `li.log-error` CSS | Scrollable bullet list recording timestamped actions; blocked illegal transitions appear highlighted in bold red. |

### HTML Structure (Lines 158–191)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **160–166** | Header with `#reset-data-btn` and `login.html` Logout link | Lets admins (and Selenium tests) reset demo data back to its clean initial 4 accounts with one click. |
| **168–185** | Client Accounts card: `#admin-notification` + `#accounts-table` (`<tbody id="accounts-tbody">`) | Table shell whose rows are rendered dynamically by JavaScript from `accounts`. |
| **187–190** | Activity / Audit Log card (`<ul id="audit-log">`) | Displays the live chronological audit trail (newest entry at the top). |

### JavaScript State Machine, Audit Log & Live Sync (Lines 193–351)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **195–202** | `STORAGE_KEY` & `DEFAULT_ACCOUNTS` | Uses the exact same `localStorage` key (`"bankingSystemAccounts"`) as `dashboard.html` so both pages stay synchronized! Seeds 4 sample accounts covering all 4 states: `ACC-1001` (`Verified`), `ACC-1002` (`Unverified`), `ACC-2001` (`Suspended`), and `ACC-3001` (`Closed`). |
| **204–207** | DOM element references | Grabs `tbody`, `notificationEl`, `auditLogEl`, and `resetBtn`. |
| **209–231** | `loadAccounts()` & `saveAccounts()` | Reads saved account states from `localStorage` (or seeds `DEFAULT_ACCOUNTS` on first visit) and saves any update back to `localStorage`. |
| **233–254** | `statusClassFor`, `setAdminNotification`, `addAuditEntry` | Maps status names to CSS badge colors, updates `#admin-notification`, and prepends timestamped entries (`[HH:MM:SS] ...`) to `#audit-log`. |
| **257–296** | `applyTransition(accountNumber, action)` — **State Transition Matrix Enforcement** | Enforces Guidelines Section 3:<br>- `Verify`: ONLY allowed when `current === "Unverified"` → `"Verified"`<br>- `Suspend`: ONLY allowed when `current === "Verified"` → `"Suspended"`<br>- `Appeal`: ONLY allowed when `current === "Suspended"` → `"Verified"` (so appealing a `Closed` account is blocked!)<br>- `Close`: Allowed whenever `current !== "Closed"` → `"Closed"`<br>- **Lines 282–287:** If `nextStatus` is `null`, blocks the transition, shows a red error in `#admin-notification`, logs `"BLOCKED — ..."` in `#audit-log`, and leaves the account status unchanged.<br>- **Lines 289–295:** If valid, updates `acc.status`, persists to `localStorage`, immediately re-renders the table (`renderTable()`), and logs the transition. |
| **298–338** | `renderTable()` | Rebuilds every table row with predictable IDs (`row-ACC-1001`, `status-ACC-1001`, `verify-ACC-1001`, `suspend-ACC-1001`, `appeal-ACC-1001`, `close-ACC-1001`, `open-dashboard-ACC-1001`) and attaches click listeners to every button so Selenium can click any button directly by ID. |
| **340–346** | `resetBtn` click handler | Restores `DEFAULT_ACCOUNTS`, saves to `localStorage`, refreshes the table, and logs the reset. |
| **348–349** | Startup calls | Renders the initial table and logs that the Admin portal loaded. |
