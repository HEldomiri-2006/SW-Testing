# Line-by-Line Code Explanation: `login.html`

**Source File:** `src/main/resources/gui/login.html`  
**Role in the System:** **Page 1 — Login & Role Selection Page** required by Section 2 (Page 1) of `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`. Authenticates users using exact Client ID (`ACC-XXXX`), Password/PIN (4–8 alphanumeric), and Role Selection (`Client` or `Administrator`) validation rules before routing them to `dashboard.html` or `admin.html`.

---

## Line-by-Line Breakdown

### Document Setup & CSS Styling (Lines 1–119)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **1–6** | `<!DOCTYPE html>` ... `<title>Banking System - Login & Role Selection</title>` | Standard HTML5 header, UTF-8 character encoding, mobile-friendly viewport, and page title. |
| **7–28** | `*`, `body`, `.card` CSS | Centers the login card vertically and horizontally (`display: flex; align-items: center; justify-content: center`) on a dark navy banking gradient background with a white card container. |
| **29–67** | `h1`, `.subtitle`, `.form-group`, `label`, `input`, `.hint` CSS | Styles clean form labels, input fields with focus highlight (`#2563eb`), and helper hints below each box. |
| **68–88** | `.role-group`, `.role-option` CSS | Places the **Client** and **Administrator** role radio buttons side by side in clickable bordered cards. |
| **89–103** | `#login-btn` CSS | Full-width blue primary Login button with hover color shift. |
| **104–118** | `#login-error`, `#login-error.visible` CSS | Red error banner that starts hidden (`display: none`) and becomes visible (`display: block`) whenever JavaScript adds the `.visible` class. |

### HTML Form Markup (Lines 120–156)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **121–123** | `<main class="card">` + heading & subtitle | Main login container shown on screen. |
| **125** | `<form id="login-form" novalidate>` | The `novalidate` attribute disables browser pop-up tooltips so our **exact official error strings** always render visibly inside `#login-error` where Selenium can read and verify them! |
| **126–130** | `#client-id` text input | Text box for the Client ID (e.g., `ACC-1001`). Selenium finds it using `By.id("client-id")`. |
| **132–136** | `#password` password input | Masked input for the 4–8 character alphanumeric Password/PIN (`By.id("password")`). |
| **138–150** | `#role-client` & `#role-admin` radio buttons | Both share `name="role"` so the user can choose only one role (`Client` or `Administrator`). |
| **152** | `<button type="submit" id="login-btn">Login</button>` | Triggers the form's `submit` event when clicked. |
| **154** | `<div id="login-error" role="alert" aria-live="polite"></div>` | Displays exact validation error messages; `role="alert"` also makes it accessible to screen readers. |

### JavaScript Validation & Role Routing (Lines 158–221)
| Line(s) | Code / Section | Plain-English Explanation |
| :--- | :--- | :--- |
| **159–163** | IIFE `(function () { ... })()` + `getElementById` calls | Wraps our code so variables stay private, and grabs references to the form, inputs, and `#login-error`. |
| **165–173** | `showError(message)` & `clearError()` | Helper functions to display an error string in `#login-error` (adding `.visible`) or reset it cleanly before each submission. |
| **175–181** | `form.addEventListener("submit", ...)` | Intercepts form submission with `event.preventDefault()` (stops the page from blindly reloading), clears any previous error, and reads `clientId`, `password`, and whichever `role` radio button is `:checked`. |
| **184–187** | `if (clientId.length === 0)` | Rule 1a: If blank, shows **`"Client ID cannot be blank."`** and stops (`return`). |
| **188–191** | `if (!/^ACC-\d{4}$/.test(clientId))` | Rule 1b: Regular expression `^ACC-\d{4}$` requires exact prefix `ACC-` followed by exactly 4 digits (8 chars total). Otherwise shows **`"Invalid format. Expected format: ACC-XXXX."`**. |
| **194–197** | `if (password.length < 4)` | Rule 2a: Shows **`"Password must be at least 4 characters long."`**. |
| **198–201** | `if (password.length > 8)` | Rule 2b: Shows **`"Password cannot exceed 8 characters."`**. |
| **202–205** | `if (!/^[A-Za-z0-9]+$/.test(password))` | Rule 2c: Regular expression allows only letters and digits. Special characters trigger **`"Password must contain alphanumeric characters only."`**. |
| **208–211** | `if (!selectedRoleInput)` | Rule 3: If neither radio button is selected, shows **`"Please select a user role."`**. |
| **213–218** | Role routing (`window.location.href = ...`) | All validations passed! Sends `Client` users to `dashboard.html?account=ACC-XXXX` and `Administrator` users to `admin.html?admin=ACC-XXXX`. |
