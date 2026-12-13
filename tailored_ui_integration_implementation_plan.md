# Tailored Implementation Plan: UI Testing (Section C) & Integration Testing (Member 5)

> **Course:** Software Testing, Validation & Verification (CSE341 / CSE338 / CSE225 — Fall 2026, Dr. Islam El-Maddah)  
> **Project:** Designing and Executing Tests for a Banking System  
> **Role:** Member 5 — **UI Testing (Section C)** & **Integration Testing**  
> **Direct Grading Impact:** **15% UI Testing** + major contribution to **15% Documentation & Creativity** (plus Integration Testing deliverables)  
> **Repository Root:** `SW-Testing/` *(Important: Your Maven project sits directly in `SW-Testing/`, NOT inside a nested `banking-testing-project/` subfolder as mentioned in earlier generic guides.)*

---

## Table of Contents
1. [Beginner's Glossary: Tools, Libraries & Concepts Explained Simply](#1-beginners-glossary-tools-libraries--concepts-explained-simply)
2. [Complete Requirements Audit (Zero Missed Requirements from the PDF)](#2-complete-requirements-audit-zero-missed-requirements-from-the-pdf)
3. [Critical Findings & Gotchas Discovered in Your Current Workspace](#3-critical-findings--gotchas-discovered-in-your-current-workspace)
4. [Exact File Inventory: What We Will Create, Modify, and Leave Untouched](#4-exact-file-inventory-what-we-will-create-modify-and-leave-untouched)
5. [Step-by-Step Implementation Plan (Phases 0–7)](#5-step-by-step-implementation-plan-phases-07)
6. [Team Coordination & Final Verification Checklist](#6-team-coordination--final-verification-checklist)

---

## 1. Beginner's Glossary: Tools, Libraries & Concepts Explained Simply

This plan assumes **zero prior knowledge** of Java testing frameworks or web automation. Here is every tool and concept we will use, explained in plain English:

### Build & Programming Tools
| Tool / Version | What It Is (Plain English) | Why We Use It Here |
| :--- | :--- | :--- |
| **Java 17 (JDK 17)** | The programming language and compiler configured in your `pom.xml`. | All application classes (`Account`, `AccountService`, `ClientController`) and all automated tests are written in Java 17. |
| **Apache Maven (`mvn`)** | A build and dependency manager for Java. It reads `pom.xml`, automatically downloads libraries (JUnit, Mockito, Selenium), compiles code, and runs tests. | Lets us run one simple command (like `mvn test`) to compile everything, execute all tests, and generate coverage reports. |
| **`pom.xml`** | Maven's project configuration file in the root folder (`SW-Testing/pom.xml`). | Already pre-configured with **JUnit 5.10.2**, **Mockito 5.11.0**, **Selenium 4.19.1**, **Surefire 3.2.5**, and **JaCoCo 0.8.12**. You do not need to manually download `.jar` files. |
| **Git & Feature Branches** | Version control software that tracks code changes and lets 6 teammates work in parallel without overwriting each other's files. | We create a dedicated branch (`feature/ui-and-integration-testing`) so our work stays isolated until we merge it safely into `main`. |

### Testing Frameworks & Plugins (Already Configured in `pom.xml`)
| Tool / Version | What It Is (Plain English) | Key Building Blocks You Will See |
| :--- | :--- | :--- |
| **JUnit 5** (`junit-jupiter` 5.10.2) | The standard Java framework for writing and running automated tests. | - `@Test`: Marks a method as a test case.<br>- `@BeforeEach` / `@AfterEach`: Code that runs automatically before/after *every* test (e.g., creating fresh accounts or closing the browser).<br>- **Assertions** (`assertEquals`, `assertTrue`, `assertFalse`): Checks whether the actual result matches the expected result. If not, the test fails. |
| **Mockito** (`mockito-core` & `mockito-junit-jupiter` 5.11.0) | A Java library that creates **mocks** — fake, controllable stand-in objects that pretend to be real dependencies (such as a database or service). | - `@ExtendWith(MockitoExtension.class)`: Enables Mockito inside JUnit 5.<br>- `@Mock`: Creates a fake version of a class/interface (e.g., `AccountService` or `AccountRepository`).<br>- `@InjectMocks`: Creates the real class we are testing (e.g., `ClientController`) and automatically plugs the `@Mock` objects into its constructor.<br>- `when(mock.method()).thenReturn(value)`: Programs the fake object to return a specific answer.<br>- `verify(mock).method(...)`: Proves our code actually called that dependency.<br>- `verifyNoInteractions(mock)`: Proves our code stopped early (e.g., on invalid input) and never bothered the service/database. |
| **Selenium WebDriver** (`selenium-java` 4.19.1) | A browser automation robot. It launches a real web browser (Google Chrome or Microsoft Edge), opens your HTML pages, types text into inputs, clicks buttons, and reads what appears on the screen. | - **Headless mode** (`--headless=new`): Runs Chrome/Edge invisibly in the background so tests run fast without popping up 9 windows on your screen.<br>- **Selenium Manager**: Built into Selenium 4.19+; automatically finds/downloads the matching ChromeDriver or EdgeDriver for your installed browser.<br>- `driver.findElement(By.id("deposit-btn"))`: Finds a specific HTML element by its unique `id`.<br>- `element.isEnabled()`: Returns `true` if a button can be clicked, `false` if it is disabled.<br>- `element.getText()`: Reads the visible text inside a label or notification box.<br>- `TakesScreenshot`: Lets Selenium save a PNG screenshot of the page automatically. |
| **Maven Surefire Plugin** (3.2.5) | The Maven plugin that discovers and executes JUnit 5 tests (`*Test.java`) during `mvn test`. | Lets us run a single test file (e.g., `mvn test -Dtest=BankingIntegrationTest`) or the entire team's suite (`mvn test`). |
| **JaCoCo** (`jacoco-maven-plugin` 0.8.12) | **Ja**va **Co**de **Co**verage tool. Measures what percentage of your Java lines and `if/else` branches were actually executed by your tests. | Automatically generates an interactive visual report at `target/site/jacoco/index.html` whenever you run `mvn test`. Green = covered, Red = missed. |

### Software Architecture & Web Concepts Explained Simply
- **Layered Architecture (`GUI → ClientController → AccountService → AccountRepository / Account`):**
  Think of a bank branch:
  1. **GUI (`login.html`, `dashboard.html`)** = The ATM screen or paper form the customer sees.
  2. **`ClientController`** = The **front-desk teller**. Takes raw text from the GUI (like `"250.00"` or `"abc"`), checks that the text is valid and not blank/negative, asks the back-office service to process it, and returns a clear message back to the customer (like `"Deposit successful"`).
  3. **`AccountService`** = The **back-office manager**. Finds the account(s), coordinates multi-step operations like transfers (withdraw from Account A, deposit into Account B, and undo/rollback if Account B fails), and tells the database to save updates.
  4. **`Account`** = The **account ledger object** (provided in PDF Pages 4–5). Stores `balance` and `status` and enforces core deposit/withdraw rules.
  5. **`AccountRepository`** = The **database filing cabinet** (an interface). In real integration tests we use an in-memory map; in mocked integration tests we replace it with a Mockito `@Mock` to verify database reads and saves without needing a real SQL server.
- **Constructor Injection:** Passing a dependency into a class via its constructor (e.g., `public ClientController(AccountService accountService)`). This makes testing easy because we can pass a *mock* `AccountService` in one test and a *real* `AccountService` in another.
- **Local `file://` URLs:** Web browsers can open HTML files directly from your hard drive (e.g., `file:///C:/Users/.../dashboard.html`) without starting a web server.
- **URL Query Parameters (`?status=Suspended&balance=1000`):** Extra key-value settings added after a `?` at the end of a URL. JavaScript inside `dashboard.html` reads these parameters when the page loads so Selenium can deterministically open the exact state (`Verified`, `Suspended`, or `Closed`) it wants to test.
- **Browser DevTools (`F12`):** Built into Chrome and Edge. Pressing `F12` lets you inspect HTML tags, verify `id` attributes, and see JavaScript console errors while manually testing your pages.
- **Windows Snipping Tool (`Win + Shift + S`):** Built-in Windows screenshot tool used to crop the visual UI defects directly from Pages 2–3 of `term_project_Fall_2026.pdf` and save them as `.png` files.

---

## 2. Complete Requirements Audit (Zero Missed Requirements from `term_project_Fall_2026.md`)

Every single requirement from `term_project_Fall_2026.md` that touches **UI Testing** or **Integration Testing** is mapped below so **nothing can be overlooked**:

| Spec Section | Exact Requirement from `term_project_Fall_2026.md` | How Our Plan Satisfies It | Deliverable / File |
| :--- | :--- | :--- | :--- |
| **Page 1** | Artifacts cover GUI files for **login, account dashboard, transaction pages** and Java classes for **`ClientController`**, **`AccountService`**, and module linking (**"controller calls service, database updates"**). | Build complete `login.html` and `dashboard.html` (which houses the transaction controls per Pages 2–3); implement `AccountRepository` (database layer), `AccountService`, and `ClientController`. | `login.html`, `dashboard.html`, `AccountRepository.java`, `AccountService.java`, `ClientController.java` |
| **Page 2** | Client Dashboard GUI must contain:<br>• **Text fields:** Client Name (`John Doe`), Account Number (`123456789`), Balance (`$1,000.00`)<br>• **Buttons:** `Deposit`, `Withdraw`, `Transfer`, `View Statement`<br>• **Status Label:** shows `Verified`, `Suspended`, `Closed`<br>• **Notification box:** shows success/failure messages (e.g., `"Deposit successful"`) | Implement all 4 groups of elements in `dashboard.html` with clean HTML IDs, plus amount & recipient inputs so transactions actually work, and verify every element automatically with Selenium. | `src/main/resources/gui/dashboard.html` & `DashboardUITest.java` (`UI02`, `UI03`) |
| **Page 2** | Test **UI input validation**, **button visibility**, and **state-dependent behavior** (e.g., transfer disabled when `"Suspended"`). | Test all 3 states (`Verified`, `Suspended`, `Closed`) and invalid inputs (`""`, `"abc"`, `"0"`, `"-50"`, overdraft) via both Selenium tests and a Manual UI Checklist. | `DashboardUITest.java` (`UI03`–`UI08`) & `docs/5_UI_Integration_Test_Cases.md` |
| **Pages 2–3** | Provided GUI mockups & state transitions (`Verify → Verified`, `Violation → Suspended`, `AdminAction → Closed`, `Appeal → Verified (from Suspended)`). | Analyze Pages 2–3 mockups for all real UI/UX defects (8 concrete defects identified!), crop screenshots directly from the PDF, and document them in the UI Bug List. | `docs/4_UI_Bug_List.md` & `docs/ui_screenshots/` |
| **Pages 4–5** | Provided `Account` class (`deposit`, `withdraw`, `getBalance`, `setStatus`). | Keep `Account.java` untouched (so Members 1–4's tests never break) and protect its known `withdraw(negative)` flaw inside `ClientController` validation. | `Account.java` (read-only), `ClientController.java`, `BankingIntegrationTest.java` (`IT04`) |
| **Page 6** | **UI Testing functional checks:**<br>1. Proper rendering of status label<br>2. Buttons disabled based on state<br>3. Input validation errors displayed<br>4. Optionally simulate with Selenium (e.g., `assertTrue(button.isEnabled())`) | Explicitly assert all 3 checks using Selenium (`assertEquals`, `assertTrue(btn.isEnabled())`, `assertFalse(btn.isEnabled())`) across all account states. | `src/test/java/com/bank/ui/DashboardUITest.java` (`UI01`–`UI09`) |
| **Page 8** | State action rules:<br>• `Verified`: Deposit, Withdraw (and Transfer, View Statement) allowed<br>• `Suspended`: View only; Withdraw & Transfer illegal<br>• `Closed`: View only; Deposit, Withdraw (and Transfer) illegal | Enforce exact button-enabling rules in `dashboard.html` and verify them in `DashboardUITest.java` & `BankingIntegrationTest.java` (plus confirm `Suspended` + `Deposit` edge case with Member 4). | `dashboard.html`, `DashboardUITest.java`, `BankingIntegrationTest.java` |
| **Page 9** | **Integration Testing:**<br>Simulate user flow from **GUI → Controller → Account methods**:<br>• Deposit clicked → controller validates → calls `Account.deposit()`<br>• **Mock services where needed**<br>• **Test response messages on GUI** (e.g., `"Deposit successful"`) | Implement **both**:<br>• **Group A (Mockito):** Mock `AccountService` & `AccountRepository` to verify call delegation, database updates, and early rejection on invalid input.<br>• **Group B (End-to-End):** Real `ClientController → AccountService → Account` verifying balance updates, rollback, state blocking, and exact GUI response messages. | `src/test/java/com/bank/integration/BankingIntegrationTest.java` (`IT01`–`IT14`) |
| **Page 9** | **Section C Deliverables (UI Testing):**<br>• Analyze GUI files for **input validation** and **UX errors**<br>• Create **functional tests** using tools like **Selenium** or **manual checklists** | Deliver **both** automated Selenium functional tests AND a structured Manual UI/UX Checklist, plus full UX analysis of PDF mockups and HTML files. | `DashboardUITest.java`, `docs/5_UI_Integration_Test_Cases.md`, `docs/4_UI_Bug_List.md` |
| **Page 11** | **Testing Artifacts Overview:**<br>1. **Test Case Documents** (Structured Tables: inputs & expected outputs)<br>2. **Code Coverage Report** (PDF/Text export)<br>3. **UI Bug List** (**Bullet Format** with **screenshots** and **notes**)<br>4. **Final Presentation** (Slides/Infographic) | 1. Structured UI + Integration test case tables in `docs/5_UI_Integration_Test_Cases.md`<br>2. Verify JaCoCo coverage on `ClientController` & `AccountService` for Member 2's report<br>3. Rewrite `docs/4_UI_Bug_List.md` in **bullet format** with PNG screenshots in `docs/ui_screenshots/`<br>4. Draft 2 presentation slides for Member 6 in `docs/member5_presentation_slides.md` | `docs/4_UI_Bug_List.md`, `docs/ui_screenshots/`, `docs/5_UI_Integration_Test_Cases.md`, `docs/member5_presentation_slides.md` |
| **Page 12** | **Evaluation Criteria:** UI Testing (**15%**) + Documentation & Creativity (**15%**). | Maximize score with real Selenium automation, Mockito + E2E integration tests, annotated screenshots, PDF mockup defect audit, and cross-artifact consistency notes. | All deliverables above |

---

## 3. Critical Findings & Gotchas Discovered in Your Current Workspace

Reviewing your actual repository files alongside the PDF revealed **6 important things** you must know before writing a single line of code:

1. **Repo Path Correction:** `member5_ui_integration_guide.md` mentions a subfolder called `banking-testing-project/`. In your actual workspace, **`SW-Testing/` IS the Maven project root** (`pom.xml`, `src/`, and `docs/` live directly inside `SW-Testing/`). All commands must be run from `SW-Testing/`.
2. **Do NOT Modify `src/main/java/com/bank/Account.java`:** It already matches PDF Pages 4–5 (plus `getStatus()`). Members 1, 2, 3, and 4 all test `Account.java` directly—changing its method signatures or logic could break their Black-Box, White-Box, Mutation, and State tests.
3. **Real Security Bug Hidden in `Account.withdraw()`:** Look at lines 21–27 of `src/main/java/com/bank/Account.java`:
   ```java
   public boolean withdraw(double amount) {
       if (status.equals("Closed") || status.equals("Suspended") || amount > balance) {
           return false;
       }
       balance -= amount;
       return true;
   }
   ```
   Notice that **`Account.withdraw()` NEVER checks `amount <= 0`!** If someone calls `withdraw(-100)`, `balance -= (-100)` actually **adds `$100`** to the account! Our `ClientController` validation (`amount <= 0`) will block this before it ever reaches `Account.withdraw()`, and test `IT04` will explicitly prove it with Mockito's `verifyNoInteractions(accountService)`. Highlighting this in your presentation slides is a huge QA win!
4. **Subtle Policy Discrepancy (`Suspended` + `Deposit`):**
   - `Account.deposit()` (PDF Page 4) only blocks `status.equals("Closed")`, meaning `Account.deposit(100)` returns `true` when `Suspended`.
   - Meanwhile, the State Table (PDF Page 8) says `Suspended` is `"View only"` under Allowed Actions, and lists `"Withdraw, Transfer"` under Illegal Actions.
   - **How we handle it cleanly:**
     - In `dashboard.html` when `Suspended`: definitely disable `Withdraw` and `Transfer` (matching PDF Page 2 & Page 8) and keep `View Statement` enabled. **Quickly confirm with Member 4 (State-Based)** whether `Deposit` should be enabled or disabled in `Suspended` so your UI test and their State Transition Matrix match 100%. (Default recommendation aligned with `Account.java` + Page 8's Illegal Actions column: `Withdraw` and `Transfer` disabled in `Suspended`, while noting the `"View only"` wording ambiguity in `docs/4_UI_Bug_List.md`!)
5. **Starter `docs/4_UI_Bug_List.md` Has the Wrong Format:** Right now, `docs/4_UI_Bug_List.md` contains an empty Markdown **table**. However, PDF Page 11 explicitly requires the UI Bug List in **Bullet Format** containing **screenshots and notes**. We will replace that empty table with a rich bullet-format bug report with embedded screenshots.
6. **Starter HTML & Java Files Are Nearly Empty Stubs:**
   - `AccountService.java`, `ClientController.java`, `BankingIntegrationTest.java`, and `DashboardUITest.java` are empty starter shells.
   - `login.html` has no `#login-error` element and no JavaScript validation/redirect.
   - `dashboard.html` only displays `Status: Verified` and `Balance: 0.00`—it is currently missing Client Name, Account Number, amount/recipient inputs, all 4 buttons, Notification Box, and state-locking JavaScript.

---

## 4. Exact File Inventory: What We Will Create, Modify, and Leave Untouched

### A. Existing Files We Will MODIFY (7 Files)
| # | File Path (relative to `SW-Testing/`) | Current State | What We Will Implement |
| :-: | :--- | :--- | :--- |
| 1 | `src/main/java/com/bank/AccountService.java` | Empty stub (5 lines) | Service layer coordinating account lookup, `deposit`, `withdraw`, `transfer` (with rollback on failure), and saving via `AccountRepository`. |
| 2 | `src/main/java/com/bank/ClientController.java` | Empty stub (5 lines) | Controller validating raw GUI string inputs (`""`, `"abc"`, `<= 0`), delegating to `AccountService`, and returning exact GUI notification messages (`"Deposit successful"`, etc.). |
| 3 | `src/test/java/com/bank/integration/BankingIntegrationTest.java` | Empty stub (12 lines) | 14 JUnit 5 + Mockito integration tests: Group A (mocked service/repository verification, `IT01–IT06`) + Group B (real end-to-end controller → service → account flows, `IT07–IT14`). |
| 4 | `src/main/resources/gui/login.html` | Basic form only (17 lines) | Styled login page with `#username`, `#password`, `#login-btn`, `#login-error`, client-side validation for empty/invalid credentials, and redirect to `dashboard.html` on valid login. |
| 5 | `src/main/resources/gui/dashboard.html` | Status & balance text only (14 lines) | Full Client Account Dashboard matching PDF Page 2 (`Client Name`, `Account Number`, `Balance`, `Status Label`, amount & recipient inputs, `Deposit`, `Withdraw`, `Transfer`, `View Statement`, `Notification Box`), URL query state hooks, state-based button disabling, and input validation. |
| 6 | `src/test/java/com/bank/ui/DashboardUITest.java` | Empty stub (10 lines) | 9 automated headless Selenium WebDriver tests (`UI01–UI09`) testing login, status rendering, state-dependent button enabling/disabling, valid transactions, invalid inputs, notification reset, and View Statement across all states. |
| 7 | `docs/4_UI_Bug_List.md` | Empty 7-line Markdown table | Rewritten in **Bullet Format** (per PDF Page 11) documenting all 8+ UI/UX bugs from the PDF mockups and HTML testing, each with severity, expected vs. actual behavior, embedded PNG screenshot, and QA notes. |

### B. New Files & Folders We Will CREATE (4 Items)
| # | Path (relative to `SW-Testing/`) | Purpose |
| :-: | :--- | :--- |
| 1 | `src/main/java/com/bank/AccountRepository.java` | Lightweight Java interface (`findByAccountNumber`, `save`) representing the database layer mentioned on PDF Page 1 (*"database updates"*), plus a simple default in-memory implementation or map backing so Mockito can cleanly mock DB calls in `IT06` while end-to-end tests work with zero setup. |
| 2 | `docs/ui_screenshots/` | Folder storing PNG screenshots for every bug in `docs/4_UI_Bug_List.md` (cropped from PDF Pages 2–3 + captured from HTML/Selenium). |
| 3 | `docs/5_UI_Integration_Test_Cases.md` | Structured Markdown tables (matching PDF Page 11's **Test Case Documents** requirement) containing: (a) Manual UI/UX Checklist, (b) Automated UI Test Cases (`UI01–UI09`), and (c) Integration Test Cases (`IT01–IT14`). |
| 4 | `docs/member5_presentation_slides.md` | Ready-to-copy content, visual diagram, and speaker notes for **2 slides** to hand off to Member 6 for the Final Presentation. |

### C. Files We MUST NOT Touch
- `src/main/java/com/bank/Account.java` *(shared core class tested by Members 1–4)*
- `src/main/java/com/bank/TransactionProcessor.java` *(Member 2)*
- `src/main/java/com/bank/CreditScoreService.java` *(Member 6)*
- `src/test/java/com/bank/blackbox/`, `whitebox/`, `mutation/`, `state/`, `tdd/` *(Members 1, 2, 3, 4, 6)*
- `mutants/` *(Member 3)*
- `pom.xml` *(already has all required dependencies and plugins; only edit if a dependency conflict ever occurs)*

---

## 5. Step-by-Step Implementation Plan (Phases 0–7)

Follow these phases **in exact order**. Each phase explains *what* to do, *why* it matters, and *how* to verify it succeeded before moving on.

---

### Phase 0: Workspace & Environment Preparation

**Goal:** Ensure your Git branch, Java/Maven build, and local browser (Chrome or Edge) are ready before editing code.

1. **Create your feature branch** (from inside `SW-Testing/`):
   ```powershell
   git checkout -b feature/ui-and-integration-testing
   ```
   *(Why: Keeps your changes separate from `main` while teammates push their work.)*
2. **Verify Java, Maven, and the starter build compile cleanly:**
   ```powershell
   mvn test-compile
   ```
   - **Expected outcome:** Ends with `BUILD SUCCESS`.
3. **Confirm a browser is installed for Selenium:**
   - Selenium 4.19.1 supports **Google Chrome** (default) or **Microsoft Edge** (built into Windows 10/11). We will configure `DashboardUITest.java` to use **Headless Chrome** (and fall back to **Headless Edge** if Chrome is not installed, so tests never fail on any teammate's Windows PC!).

---

### Phase 1: Baseline GUI Audit & Starter HTML Screenshots (`term_project_Fall_2026.md`)

**Goal:** Satisfy Section C's requirement to *"Analyze GUI files for input validation and UX errors"* and gather real visual evidence for the **UI Bug List** before upgrading the starter HTML files.

1. **Create the screenshots directory:** `docs/ui_screenshots/`.
2. **Capture real Chrome screenshots of the current starter HTML files** (`src/main/resources/gui/dashboard.html` and `login.html`):
   - `docs/ui_screenshots/bug01_starter_dashboard_missing_controls.png` — Proves starter `dashboard.html` is missing `Client Name`, `Account Number`, all 4 required buttons (`Deposit`, `Withdraw`, `Transfer`, `View Statement`), amount/recipient inputs, and the Notification Box.
   - `docs/ui_screenshots/bug02_starter_login_missing_error_handling.png` — Proves starter `login.html` has no `#login-error` container, no authentication/redirect logic, and unstyled raw HTML controls.
3. **Audit the specification mockup text in `term_project_Fall_2026.md` (lines 49–91, 108, 275):**
   - **BUG-01 / BUG-02 (Starter HTML):** Missing core dashboard elements & login validation/redirect (screenshots above).
   - **BUG-03 (Spec Mockup 1, line 68):** Missing Status Label in first dashboard description.
   - **BUG-04 (Spec Mockups 1–2, lines 68 & 90):** Missing Amount & Recipient input fields despite having `Deposit`, `Withdraw`, and `Transfer` buttons.
   - **BUG-05 (Spec Mockup 2, line 90):** Button label typo (`"View Statement."` with trailing period) and inconsistent punctuation (`"Deposit successful."` vs. `"Deposit successful"`).
   - **BUG-06 (Spec Consistency, lines 108 & 275):** `Suspended` state says `"View only"` in the State Table while `Account.deposit()` only blocks `"Closed"`, and Mockup 2 diagram text places `Appeal` alongside `Closed`/`Suspended` instead of strictly `Suspended → Verified`.
   - *(In Phase 5 / Step 6, Selenium will also auto-capture screenshots of the upgraded GUI in `Verified`, `Suspended`, `Closed`, and validation-error states.)*

---

### Phase 2: Implement the Integration Architecture (`AccountRepository`, `AccountService`, `ClientController`)

**Goal:** Build the clean 3-layer chain specified on PDF Pages 1 & 9:
`GUI Action → ClientController (validates text) → AccountService (coordinates rules & transfers) → Account (core logic) + AccountRepository (database layer)`

#### Step 2.1: Create `src/main/java/com/bank/AccountRepository.java`
- Define a simple interface representing database storage:
  - `Account findByAccountNumber(String accountNumber)`
  - `void save(String accountNumber, Account account)`
- Why? Because PDF Page 1 explicitly mentions *"controller calls service, database updates"* and Page 9 mentions *"Mock services where needed"*. Having this interface lets us mock database calls with Mockito in `BankingIntegrationTest` and use a simple in-memory map (`HashMap<String, Account>`) for end-to-end tests.

#### Step 2.2: Implement `src/main/java/com/bank/AccountService.java`
- Provide two constructors:
  1. `public AccountService(AccountRepository repository)` *(used with a Mockito `@Mock AccountRepository` or custom repository)*
  2. `public AccountService()` *(convenience default using an internal in-memory `HashMap` repository for quick end-to-end setup)*
- Methods to implement:
  - `public void registerAccount(String accountNumber, Account account)` — stores an account in the repository (used by tests to seed accounts like `"123456789"`).
  - `public Account findAccount(String accountNumber)` — retrieves the `Account` (returns `null` if not found).
  - `public boolean deposit(String accountNumber, double amount)`:
    1. Look up `Account` via repository; if `null`, return `false`.
    2. Call `account.deposit(amount)`.
    3. **Only if it returns `true`**, call `repository.save(accountNumber, account)`.
    4. Return the boolean result.
  - `public boolean withdraw(String accountNumber, double amount)`:
    1. Look up `Account`; if `null` or `amount <= 0`, return `false`.
    2. Call `account.withdraw(amount)`.
    3. **Only if it returns `true`**, call `repository.save(accountNumber, account)`.
    4. Return the boolean result.
  - `public boolean transfer(String fromAccountNumber, String toAccountNumber, double amount)`:
    1. Reject if `fromAccountNumber == null`, `toAccountNumber == null`, `fromAccountNumber.equals(toAccountNumber)`, or `amount <= 0`.
    2. Look up both `fromAccount` and `toAccount`; if either is `null`, return `false`.
    3. Attempt `fromAccount.withdraw(amount)`; if `false`, return `false` (no changes made).
    4. Attempt `toAccount.deposit(amount)`; if `false` (for example, destination account is `Closed`!), **roll back** by restoring `fromAccount.deposit(amount)` and return `false` without losing money!
    5. If both succeed, call `repository.save(...)` for both accounts and return `true`.

#### Step 2.3: Implement `src/main/java/com/bank/ClientController.java`
- Use **constructor injection**: `public ClientController(AccountService accountService)`.
- Implement GUI-facing handler methods that accept raw String inputs (just as text boxes on a web form send Strings!) and return the exact notification text for the GUI:
  - `public String handleDeposit(String accountNumber, String rawAmount)`
  - `public String handleWithdraw(String accountNumber, String rawAmount)`
  - `public String handleTransfer(String fromAccountNumber, String toAccountNumber, String rawAmount)`
  - `public String getAccountStatus(String accountNumber)`
  - `public double getAccountBalance(String accountNumber)`
- **Exact Input Validation Rules (checked BEFORE calling `AccountService`):**
  1. `rawAmount == null || rawAmount.trim().isEmpty()` → return `"Error: Amount is required"` (does **not** call `AccountService`).
  2. `Double.parseDouble(rawAmount.trim())` throws `NumberFormatException` → return `"Error: Invalid numeric amount"` (does **not** call `AccountService`).
  3. `amount <= 0` → return `"Error: Amount must be greater than zero"` (blocks `0` and negative inputs, preventing the `Account.withdraw(-100)` bug!).
  4. Blank recipient on transfer → return `"Error: Recipient account is required"`.
  5. Same source and recipient on transfer → return `"Error: Cannot transfer to the same account"`.
- **Exact GUI Response Messages (matching PDF Pages 2 & 9):**
  - Deposit succeeds → **`"Deposit successful"`** *(exact string required by PDF Pages 2 & 9!)*
  - Deposit fails → specific reason: `"Error: Account not found"` or `"Deposit failed: Account is closed"`
  - Withdraw succeeds → **`"Withdrawal successful"`**
  - Withdraw fails → specific reason: `"Error: Account not found"`, `"Withdrawal failed: Account is closed"`, `"Withdrawal failed: Account is suspended"`, or `"Withdrawal failed: Insufficient funds"`
  - Transfer succeeds → **`"Transfer successful"`**
  - Transfer fails → specific reason (account not found, source suspended/closed, destination closed, or insufficient funds)

---

### Phase 3: Write & Run Integration Tests (`BankingIntegrationTest.java`)

**Goal:** Prove both (1) isolated collaboration using **Mockito** and (2) real multi-layer behavior from `ClientController` down to `Account`.

Implement **14 test cases** inside `src/test/java/com/bank/integration/BankingIntegrationTest.java` organized into two clear `@Nested` JUnit 5 test classes:

#### Group A — Mocked Integration Tests (Using Mockito `@Mock`, `@InjectMocks`, `when`, `verify`, `verifyNoInteractions`)
| Test ID | Scenario | Mockito & Assertion Verification |
| :--- | :--- | :--- |
| **IT01** | Deposit clicked with `"250.00"` on valid account `"123456789"` | Mock `accountService.deposit("123456789", 250.0)` returns `true` → assert response equals `"Deposit successful"` and `verify(accountService).deposit("123456789", 250.0)`. |
| **IT02** | Deposit clicked with non-numeric text `"abc"` | Assert response equals `"Error: Invalid numeric amount"` and `verifyNoInteractions(accountService)`. |
| **IT03** | Withdraw clicked with blank input `""` | Assert response equals `"Error: Amount is required"` and `verifyNoInteractions(accountService)`. |
| **IT04** | Withdraw clicked with negative amount `"-50"` | Assert response equals `"Error: Amount must be greater than zero"` and `verifyNoInteractions(accountService)` *(proves the `Account.withdraw` bug is blocked at the controller!)*. |
| **IT05** | Mocked `AccountService.withdraw(...)` returns `false` (simulating suspended/overdraft failure) | Assert controller returns a failure message (never `"Withdrawal successful"`) and `verify(accountService).withdraw("123456789", 100.0)`. |
| **IT06** | `AccountService` + Mocked `AccountRepository` (database update verification) | On valid deposit, `verify(repository).save("123456789", account)` is called once. On failed deposit (e.g., `Closed` account), `verify(repository, never()).save(any(), any())` proves no corrupted DB write occurs! |

#### Group B — Real End-to-End Integration Tests (`ClientController` → `AccountService` → `Account`)
| Test ID | Precondition & Action | Expected Verification |
| :--- | :--- | :--- |
| **IT07** | `Verified` account (`$1,000.00`) + `handleDeposit("123456789", "200")` | Returns `"Deposit successful"`, `account.getBalance()` == `1200.0`. |
| **IT08** | `Verified` account (`$1,000.00`) + `handleWithdraw("123456789", "50")` | Returns `"Withdrawal successful"`, `account.getBalance()` == `950.0`. |
| **IT09** | `Verified` account (`$1,000.00`) + overdraft `handleWithdraw("123456789", "1500")` | Returns `"Withdrawal failed: Insufficient funds"`, balance remains `1000.0`. |
| **IT10** | `Suspended` account (`$1,000.00`) + `handleWithdraw("123456789", "50")` | Calls `Account.withdraw()` → returns `"Withdrawal failed: Account is suspended"`, balance remains `1000.0`. |
| **IT11** | `Closed` account (`$1,000.00`) + `handleDeposit("123456789", "100")` & `handleWithdraw("123456789", "50")` | Both return failure messages (`"Deposit failed: Account is closed"`, `"Withdrawal failed: Account is closed"`), balance remains `1000.0`. |
| **IT12** | Transfer `"300"` from `Verified` (`$1,000.00`) to `Verified` (`$500.00`) | Returns `"Transfer successful"`, source balance == `700.0`, destination balance == `800.0`. |
| **IT13** | Transfer `"300"` from `Verified` (`$1,000.00`) to `Closed` (`$500.00`) | Returns failure message; **rollback** keeps source at `1000.0` and destination at `500.0`. |
| **IT14** | Full account lifecycle integration: `Verified` (withdraw ok) → `Suspended` (withdraw blocked) → `Appeal`/`Verified` (withdraw ok) → `Closed` (deposit & withdraw blocked) | Every state transition and transaction result matches the state specification end-to-end. |

**How to verify Phase 3:**
```powershell
mvn test -Dtest=BankingIntegrationTest
```
- **Expected outcome:** `Tests run: 14, Failures: 0, Errors: 0, BUILD SUCCESS`.

---

### Phase 4: Build/Complete the Banking HTML GUI (`login.html` & `dashboard.html`)

**Goal:** Turn the minimal starter HTML files into a clean, working, accessible Banking GUI that fulfills **every element on PDF Page 2** and fixes the mockup UX defects so Selenium can test every behavior reliably.

#### Step 4.1: Update `src/main/resources/gui/login.html`
- **HTML Elements & Exact IDs:**
  - `#username` (text input), `#password` (password input)
  - `#login-btn` (`Login` submit button)
  - `#login-error` (initially hidden/empty error message container)
- **JavaScript Behavior:**
  - Use `novalidate` on `<form>` (or handle `submit` event via `event.preventDefault()`) so custom validation messages always render visibly inside `#login-error` instead of being swallowed by native browser tooltips (which Selenium cannot easily assert!).
  - Empty username or password → display `"Error: Username and password are required"` in `#login-error` and stay on `login.html`.
  - Wrong credentials → display `"Error: Invalid username or password"` in `#login-error` and stay on `login.html`.
  - Valid demo credentials (e.g., `johndoe` / `password123`) → redirect to `dashboard.html?status=Verified&balance=1000`.

#### Step 4.2: Update `src/main/resources/gui/dashboard.html`
- **HTML Elements & Exact IDs (100% aligned with PDF Page 2):**
  - **Client Information (clearly styled as read-only!):**
    - `#client-name` → default `John Doe` (`readonly`)
    - `#account-number` → default `123456789` (`readonly`)
    - `#account-balance` → default `$1,000.00` (`readonly` / formatted currency text)
    - `#account-status` → badge displaying `Verified`, `Suspended`, or `Closed` (color-coded green / amber / red)
  - **Transaction Inputs (fixing BUG-02 from the PDF mockups):**
    - `#amount-input` → text input for transaction amount (using `type="text"` instead of `type="number"` so users/Selenium can type `"abc"` and we can explicitly test non-numeric validation errors!)
    - `#recipient-input` → text input for destination account number (used by `Transfer`)
  - **Action Buttons (fixing BUG-05 & BUG-06):**
    - `#deposit-btn` → `"Deposit"`
    - `#withdraw-btn` → `"Withdraw"`
    - `#transfer-btn` → `"Transfer"`
    - `#statement-btn` → `"View Statement"` *(no stray period!)*
  - **Feedback & Statement Areas (fixing BUG-07):**
    - `#notification-box` → styled banner (green for success, red for error) that **always overwrites/clears** previous messages on every button click
    - `#statement-panel` → collapsible/visible transaction history log updated when `View Statement` is clicked
- **State Initialization & Button Rules via URL Query Parameters:**
  When `dashboard.html` loads, JavaScript parses `window.location.search` (e.g., `?status=Suspended&balance=1000`):
  - **`Verified`:** `#deposit-btn`, `#withdraw-btn`, `#transfer-btn`, `#statement-btn` → **all enabled**.
  - **`Suspended`:** `#withdraw-btn` and `#transfer-btn` → **disabled (`disabled = true`)**; `#statement-btn` → **enabled**. *(Confirm `#deposit-btn` state in `Suspended` with Member 4 before final freeze; if `Suspended` = strictly View-only, disable `#deposit-btn` too and match `UI04` accordingly.)*
  - **`Closed`:** `#deposit-btn`, `#withdraw-btn`, and `#transfer-btn` → **disabled (`disabled = true`)**; `#statement-btn` → **enabled**.
- **Manual Browser Check:**
  - Double-click `login.html` and `dashboard.html` to open them in Chrome/Edge.
  - Press `F12` (DevTools) to confirm zero Console errors and inspect all element IDs.
  - Test `?status=Verified`, `?status=Suspended`, and `?status=Closed` in the address bar manually.

---

### Phase 5: Write & Run Automated Selenium UI Tests (`DashboardUITest.java`)

**Goal:** Automate all Section C UI checks using **Selenium WebDriver + JUnit 5** so anyone on the team (or the grader!) can run `mvn test -Dtest=DashboardUITest` and see green automated verification.

#### Step 5.1: Setup & Teardown Structure in `src/test/java/com/bank/ui/DashboardUITest.java`
- **`@BeforeEach`:** Launch a headless browser (`ChromeDriver` with `--headless=new`, `--window-size=1280,900`; automatic fallback to `EdgeDriver` with `--headless=new` if Chrome is unavailable).
- **`@AfterEach`:** Always run `if (driver != null) { driver.quit(); }` so background browser processes never stay open on Windows.
- **URL Helper:**
  ```java
  private String guiUrl(String fileWithQuery) {
      String[] parts = fileWithQuery.split("\\?", 2);
      String base = Path.of("src/main/resources/gui/" + parts[0])
                        .toAbsolutePath().toUri().toString();
      return parts.length > 1 ? base + "?" + parts[1] : base;
  }
  ```

#### Step 5.2: Implement 9 Automated Selenium Test Cases (`UI01`–`UI09`)
| Test ID | Test Method Name | What It Automates & Asserts |
| :--- | :--- | :--- |
| **UI01** | `testLoginPageValidationAndRedirect` | Loads `login.html`: (1) empty submit displays `#login-error` and stays on `login.html`; (2) wrong password displays error; (3) valid credentials redirect to `dashboard.html`. |
| **UI02** | `testClientInfoAndStatusLabelRendering` | Verifies `#client-name` shows `"John Doe"`, `#account-number` shows `"123456789"`, `#account-balance` shows `"$1,000.00"`, and `#account-status` accurately renders `"Verified"`, `"Suspended"`, and `"Closed"`. |
| **UI03** | `testVerifiedStateButtonsAndDepositFlow` | Loads `?status=Verified&balance=1000`: asserts all 4 buttons `isEnabled() == true`; types `"200"` into `#amount-input` and clicks `#deposit-btn`; asserts `#account-balance` becomes `"$1,200.00"` and `#notification-box` displays `"Deposit successful"`. |
| **UI04** | `testVerifiedWithdrawAndTransferFlow` | Loads `?status=Verified&balance=1000`: withdraws `"150"` → balance `"$850.00"`, notification `"Withdrawal successful"`; enters recipient `"987654321"` and amount `"100"` → clicks `#transfer-btn` → balance `"$750.00"`, notification `"Transfer successful"`. |
| **UI05** | `testSuspendedStateDisablesRestrictedButtons` | Loads `?status=Suspended&balance=1000`: asserts `#account-status` equals `"Suspended"`, `assertFalse(withdrawBtn.isEnabled())`, `assertFalse(transferBtn.isEnabled())`, and `assertTrue(statementBtn.isEnabled())`. |
| **UI06** | `testClosedStateDisablesAllTransactionButtons` | Loads `?status=Closed&balance=1000`: asserts `#account-status` equals `"Closed"`, `assertFalse(depositBtn.isEnabled())`, `assertFalse(withdrawBtn.isEnabled())`, `assertFalse(transferBtn.isEnabled())`, and `assertTrue(statementBtn.isEnabled())`. |
| **UI07** | `testInvalidInputValidationErrors` | Loops through invalid inputs `""`, `"abc"`, `"0"`, and `"-50"` on Deposit & Withdraw: asserts `#notification-box` displays a clear validation error each time and `#account-balance` remains unchanged (`"$1,000.00"`). |
| **UI08** | `testOverdraftErrorAndNotificationReset` | Performs a valid deposit `"100"` (confirming `"Deposit successful"`), then attempts an overdraft withdrawal `"99999"` → asserts `"Deposit successful"` is cleared/replaced with an insufficient-funds error and balance stays `"$1,100.00"`. |
| **UI09** | `testViewStatementWorksInAllStates` | Clicks `#statement-btn` in `Verified`, `Suspended`, and `Closed` states → asserts `#statement-panel` becomes visible and displays statement info in every state. |

**How to verify Phase 5:**
```powershell
mvn test -Dtest=DashboardUITest
```
- **Expected outcome:** `Tests run: 9, Failures: 0, Errors: 0, BUILD SUCCESS`.
- *(Note on first run: Selenium Manager may need brief internet access once to download the matching ChromeDriver/EdgeDriver binary, which it caches locally for all future runs.)*

---

### Phase 6: Produce All Required Documentation Artifacts

**Goal:** Deliver every reporting artifact listed on **PDF Page 11** in the exact format requested by Dr. Islam El-Maddah.

#### Artifact 1: `docs/4_UI_Bug_List.md` *(MUST Be Bullet Format + Screenshots + Notes)*
- Replace the empty starter table with a clean **bullet-format** document containing all 8 defects from Phase 1 (plus any HTML defects discovered during testing).
- Every bullet entry must include:
  - **Bug ID & Title**
  - **Severity** (`Critical` / `High` / `Medium` / `Low`)
  - **Location** (PDF Page 2/3 Mockup or HTML file)
  - **Expected Behavior** vs. **Actual Behavior**
  - **Embedded Screenshot:** `![BUG-01](ui_screenshots/bug01_missing_status_label.png)`
  - **QA / Remediation Notes:** How it affects users and how our fixed HTML/tests address it.

#### Artifact 2: `docs/5_UI_Integration_Test_Cases.md` *(Structured Tables per PDF Page 11)*
Create structured tables ready to include directly in the team's Master Test Case Document:
1. **Table 1 — Manual UI & UX Checklist** (`Check ID | Screen | Element / Rule | State | Expected Behavior | Actual Result | Pass/Fail | Notes`)
2. **Table 2 — Automated Selenium UI Test Cases (`UI01–UI09`)** (`Test ID | Test Method | Precondition / URL | Input / Action | Expected Output | Actual Output | Status`)
3. **Table 3 — Integration Test Cases (`IT01–IT14`)** (`Test ID | Type (Mocked/E2E) | Precondition | Input / Flow | Expected Output & Mock Verification | Actual Output | Status`)

#### Artifact 3: `docs/member5_presentation_slides.md` *(Handoff to Member 6)*
Prepare concise slide content for **2 slides**:
- **Slide 1 — UI Testing (Section C):** Summary of Manual Checklist + 9 Selenium WebDriver tests (`UI01–UI09`, 100% pass), plus 2–3 key annotated bug screenshots from `docs/ui_screenshots/` (`BUG-01`, `BUG-02`, `BUG-06`).
- **Slide 2 — Integration Testing:** Flow diagram (`GUI → ClientController → AccountService → AccountRepository / Account`), summary of 14 Mockito + E2E integration tests (`IT01–IT14`), and highlight of the **real security bug caught** (`Account.withdraw(-50)` blocked by `ClientController` validation + `verifyNoInteractions`).

#### Artifact 4: Code Coverage Verification (JaCoCo)
- Run `mvn clean test` and open `target/site/jacoco/index.html` in a browser.
- Inspect the coverage rows for `ClientController` and `AccountService` to confirm high line & branch coverage, so Member 2's exported JaCoCo PDF report (`docs/3_Code_Coverage_Report.pdf`) looks strong across the entire `com.bank` package.

---

### Phase 7: Final Verification, Team Sync & Submission Handoff

1. **Run the entire project's test suite** (not just your own files!) to ensure zero regressions:
   ```powershell
   mvn clean test
   ```
2. **Verify every image path in `docs/4_UI_Bug_List.md`** renders properly in Markdown Preview (VS Code `Ctrl + Shift + V`).
3. **Sync with teammates:**
   - **Member 4 (State-Based):** Confirm exact `Suspended` + `Deposit` rule so `dashboard.html` and `AccountStateTest.java` agree 100%.
   - **Member 1 (Master Test Case Doc):** Share `docs/5_UI_Integration_Test_Cases.md`.
   - **Member 6 (Presentation Lead):** Share `docs/member5_presentation_slides.md` + selected PNGs from `docs/ui_screenshots/`.
4. **Commit & push your feature branch** to GitHub and open a Pull Request into `main`:
   ```powershell
   git status
   git add src/main/java/com/bank/AccountRepository.java src/main/java/com/bank/AccountService.java src/main/java/com/bank/ClientController.java src/main/resources/gui/ src/test/java/com/bank/integration/ src/test/java/com/bank/ui/ docs/
   git commit -m "Implement UI testing (Selenium), integration testing (Mockito + E2E), and UI Bug List"
   git push -u origin feature/ui-and-integration-testing
   ```

---

## 6. Team Coordination & Final Verification Checklist

Before declaring Member 5's work 100% complete, verify every box below:

- [ ] **No unintended changes** to `Account.java`, `pom.xml`, or teammates' test packages.
- [ ] **Phase 1:** All 8 UI/UX defects from `term_project_Fall_2026.pdf` Pages 2–3 cropped and saved in `docs/ui_screenshots/`.
- [ ] **Phase 2:** `AccountRepository.java`, `AccountService.java`, and `ClientController.java` implemented with clean validation, transfer rollback, and exact GUI messages (`"Deposit successful"`, etc.).
- [ ] **Phase 3:** `BankingIntegrationTest.java` passes all 14 tests (`IT01–IT06` Mockito + `IT07–IT14` End-to-End).
- [ ] **Phase 4:** `login.html` and `dashboard.html` implement every PDF Page 2 element (`Client Name`, `Account Number`, `Balance`, `Status Label`, `Notification Box`, `Deposit`, `Withdraw`, `Transfer`, `View Statement`) + amount/recipient inputs + state-based button locking.
- [ ] **Phase 5:** `DashboardUITest.java` passes all 9 headless Selenium WebDriver tests (`UI01–UI09`) with clean `driver.quit()` teardown.
- [ ] **Phase 6:** `docs/4_UI_Bug_List.md` written in **Bullet Format** with embedded PNG screenshots and detailed QA notes.
- [ ] **Phase 6:** `docs/5_UI_Integration_Test_Cases.md` completed with structured tables for Manual UI Checklist, Automated UI tests, and Integration tests.
- [ ] **Phase 6:** `docs/member5_presentation_slides.md` drafted and shared with Member 6.
- [ ] **Phase 7:** Full `mvn clean test` passes with zero errors, and `target/site/jacoco/index.html` shows strong coverage on `ClientController` and `AccountService`.

---

## 7. Addendum: Official Guidelines & Code Package Integration (`Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx` + `BankingSystemCodePackage.java`)

Two additional official files were added to the project and integrated directly into our plan and codebase:

### A. Official Backend Code (`BankingSystemCodePackage.java`)
- Integrated into `com.bank` (`Account.java`, `AccountService.java`, `ClientController.java`) while keeping 100% backward compatibility with the original 2-argument `Account(double, String)` constructor and `AccountRepository` Mockito support:
  - `Account`: adds `accountNumber`, `transfer(targetAccount, amount, transferLimit)`, `updateStatus(trigger)`, and `amount <= 0` guard in `withdraw`.
  - `AccountService`: matches official methods `addAccount`, `findAccount`, `processDeposit`, `processWithdrawal`, plus `processTransfer` with repository persistence.
  - `ClientController`: enforces `dailyTransferLimit = 1000.0`, matches official `handleDeposit`, `handleWithdrawal`, `handleTransfer` and their exact return strings, plus GUI string-validation overloads (`handleDepositInput`, `handleWithdrawalInput`, `handleTransferInput`).

### B. Three Mandatory Operational GUI Pages (`Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`, Section 2)
1. **Page 1 — `src/main/resources/gui/login.html` (Login & Role Selection):**
   - **Client ID (`ACC-XXXX`, 8 chars):** blank → `'Client ID cannot be blank.'`; invalid format → `'Invalid format. Expected format: ACC-XXXX.'`
   - **Password/PIN (4–8 alphanumeric chars):** `< 4` → `'Password must be at least 4 characters long.'`; `> 8` → `'Password cannot exceed 8 characters.'`; non-alphanumeric → `'Password must contain alphanumeric characters only.'`
   - **Role Selection (`Client` / `Administrator`):** unselected → `'Please select a user role.'`; valid `Client` → routes to `dashboard.html`; valid `Administrator` → routes to `admin.html`.
2. **Page 2 — `src/main/resources/gui/dashboard.html` (Client Dashboard):**
   - Account Summary Card (`ACC-1001`, Client Name, Balance, Status Label dynamically styled **Green** for `Verified`, **Orange** for `Suspended`, **Red** for `Closed`).
   - Transaction Panel (`Amount`, `Target Account`, `Deposit`, `Withdraw`, `Transfer` with `$1,000.00` limit, `View Statement`) + Notification Box / Toast Area.
   - `Suspended` disables `Withdraw` and `Transfer`; `Closed` disables all transaction buttons.
   - Syncs live account status changes from `admin.html` via `localStorage`.
3. **Page 3 — `src/main/resources/gui/admin.html` (Admin Approval & Account Management Workflow):**
   - Client Account Table (`Account Number`, `Owner Name`, `Current Status`), per-row action buttons (`Verify`, `Suspend/Violation`, `Close/AdminAction`, `Appeal/Reinstate`), and Activity / Audit Log pane.
   - Enforces the official State Transition Matrix (blocks illegal transitions such as appealing a `Closed` account).
   - Real-time UI refresh: clicking `Suspend` instantly updates the status label and locks out that client's dashboard via `localStorage`.
