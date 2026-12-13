# Line-by-Line Code Explanation: `dashboard.html`

**Source File:** `src/main/resources/gui/dashboard.html`  
**Role in the System:** **Page 2 — Client Account Dashboard** implementing every element from `term_project_Fall_2026.md` (Client Name, Account Number, Balance, Status Label, Notification Box, Deposit/Withdraw/Transfer/View Statement) AND Section 2 of `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx` (dynamic Green/Orange/Red status colors, state-based button disabling, inline input validation, `$1,000.00` daily transfer limit, and live `localStorage` sync with `admin.html`).

---

## Line-by-Line Breakdown

### CSS Styling & Dynamic Status Colors (Lines 1–195)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **1–65** | Layout, topbar, `.card`, `.summary-grid` CSS | Builds a clean, centered 720px banking dashboard layout with two cards (Account Summary + Transactions) and a 2-column grid. |
| **66–75** | `.readonly-field` CSS | Gives Client Name, Account Number, and Balance a light grey read-only appearance (fixing BUG-03 from the original mockups so users don't think they can type their own balance!). |
| **76–96** | `.status-badge` + `.status-verified` (`#16a34a` **Green**), `.status-suspended` (`#ea580c` **Orange**), `.status-closed` (`#dc2626` **Red**), `.status-unverified` (Slate) | Implements the exact dynamic color-coding required by Guidelines Section 2 (Page 1). |
| **97–155** | Input boxes, 4-button grid, active button colors, and `button:disabled` CSS | Makes enabled buttons clearly colorful and clickable, while `button:disabled` turns grey with `cursor: not-allowed` so disabled states are visually unmistakable (fixing BUG-06!). |
| **156–178** | `#notification-box`, `.notification-success`, `.notification-error` CSS | Color-codes feedback banners (green for success, red for error) so users immediately spot validation failures. |
| **179–194** | `#statement-panel` & `#statement-list` CSS | Keeps the Account Statement card hidden until `View Statement` is clicked. |

### HTML Structure (Lines 196–258)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **198–204** | `<header class="topbar">` | Displays page title plus quick navigation links to `login.html` (Logout) and `admin.html` (Admin Portal). |
| **207–227** | **Account Summary Card** (`#client-name`, `#account-number`, `#account-balance`, `#account-status`) | Read-only inputs (`readonly` attribute) for Client Name, Account Number, and Balance, plus the dynamic color Status Badge. |
| **230–251** | **Transaction Panel** (`#amount-input`, `#recipient-input`, `#deposit-btn`, `#withdraw-btn`, `#transfer-btn`, `#statement-btn`, `#notification-box`) | Uses `type="text"` on `#amount-input` intentionally so users/Selenium can type `"abc"` and verify our inline non-numeric validation error. Notice `"View Statement"` has no stray trailing period (fixing the spec mockup typo). |
| **254–257** | **Statement Panel** (`#statement-panel`, `#statement-list`) | Displays every opening balance and transaction line item when `View Statement` is clicked. |

### JavaScript State Loading, Validation & Transactions (Lines 260–465)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **262–277** | Constants (`DAILY_TRANSFER_LIMIT = 1000.0`, `STORAGE_KEY = "bankingSystemAccounts"`) & DOM element lookups | Grabs references to every input, button, badge, and panel by ID. |
| **279–304** | URL query parameters + `localStorage` sync | Reads `?account=...&status=...&balance=...&name=...` from the URL AND checks `localStorage` for updates made by `admin.html`. This allows BOTH: (1) real-time lock-out when an Admin clicks `Suspend` on `admin.html`, and (2) deterministic `?status=Suspended&balance=1000` URLs for Selenium tests! |
| **306–315** | `statementEntries` & `formatCurrency(value)` | Tracks transaction history and formats numbers cleanly as USD currency (e.g., `1200` → `"$1,200.00"`). |
| **317–325** | `setNotification(message, type)` | Removes old success/error classes and replaces `#notification-box` text on every action so stale `"Deposit successful"` messages can never remain after a failed action! |
| **327–355** | `applyStatusUI()` | Updates `#account-status` text + color class (`status-verified` / `status-suspended` / `status-closed` / `status-unverified`) and sets `.disabled` on buttons:<br>- `Verified`: all enabled<br>- `Suspended`: `Withdraw` and `Transfer` disabled<br>- `Closed` / `Unverified`: `Deposit`, `Withdraw`, and `Transfer` disabled<br>- `View Statement`: always enabled in all states! |
| **357–371** | `renderSummary()` & `renderStatement()` | Refreshes the displayed name, account number, formatted balance, status badge, and statement bullet list. |
| **373–389** | `parseValidAmount()` | Validates `#amount-input`: blank → `"Error: Amount is required"`; non-numeric (regex check) → `"Error: Invalid numeric amount"`; `<= 0` → `"Error: Amount must be greater than zero"`. Returns `null` on error or the valid `number` on success. |
| **391–405** | **Deposit button handler** | Blocks `Closed`/`Unverified`, validates amount, adds to `currentBalance`, updates summary & statement, and displays `"Deposit successful"`. |
| **407–425** | **Withdraw button handler** | Blocks `Closed`/`Suspended`/`Unverified`, validates amount, prevents overdraft (`amount > currentBalance`), subtracts from `currentBalance`, updates summary & statement, and displays `"Withdrawal successful"`. |
| **427–454** | **Transfer button handler** | Blocks `Closed`/`Suspended`/`Unverified`, requires non-blank recipient different from source account, validates amount, enforces `amount > DAILY_TRANSFER_LIMIT` (`$1,000.00`) and `amount > currentBalance` (showing `"Transfer failed: Check status, balance, or transfer limit ($1000.0)"`), deducts balance, logs transfer, and displays `"Transfer successful"`. |
| **456–460** | **View Statement button handler** | Renders the latest entries, reveals `#statement-panel`, and updates `#notification-box`. |
| **462–463** | Initial `renderSummary(); renderStatement();` | Populates the page immediately on load. |
