# Complete Guide to Every File & Folder in the Project

This document explains what **every single folder and file** inside your `SW-Testing/` Maven repository does, how they connect together, and which team member owns each part.

---

## 1. Visual Project Tree (`SW-Testing/`)

```text
SW-Testing/
├── pom.xml                                  # Maven build, Java 17, JUnit 5, Mockito, Selenium, JaCoCo
├── README.md                                # Project overview and how to run tests / view coverage
├── .gitignore                               # Files excluded from Git (target/, IDE files, etc.)
├── target/                                  # Auto-generated compiled classes & JaCoCo reports (not in Git)
├── src/
│   ├── main/
│   │   ├── java/com/bank/                   # Production Java application code (5 classes)
│   │   │   ├── Account.java
│   │   │   ├── AccountService.java
│   │   │   ├── ClientController.java
│   │   │   ├── CreditScoreService.java
│   │   │   └── TransactionProcessor.java
│   │   └── resources/gui/                   # Web UI pages tested by Selenium (3 HTML files)
│   │       ├── login.html
│   │       ├── dashboard.html
│   │       └── admin.html
│   └── test/java/com/bank/                  # Automated JUnit 5 test suites grouped by testing type
│       ├── blackbox/AccountBlackBoxTest.java
│       ├── whitebox/AccountWhiteBoxTest.java
│       ├── whitebox/TransactionProcessorTest.java
│       ├── mutation/AccountMutationTestSuite.java
│       ├── state/AccountStateTest.java
│       ├── integration/BankingIntegrationTest.java
│       ├── ui/DashboardUITest.java
│       └── tdd/CreditScoreServiceTest.java
├── mutants/                                 # 6 mutant copies of Account.java (kept outside src/)
│   ├── M1_DepositBoundary/
│   ├── M2_DepositStatus/
│   ├── M3_DepositCalc/
│   ├── M4_WithdrawBoundary/
│   ├── M5_WithdrawStatus/
│   └── M6_WithdrawCalc/
└── docs/                                    # Deliverables: CFGs, UI bug list, screenshots, tables, slides
    ├── 2_Control_Flow_Graphs/
    ├── 4_UI_Bug_List.md
    ├── 5_UI_Integration_Test_Cases.md
    ├── member5_presentation_slides.md
    ├── ui_screenshots/
    └── code_explanations/
```

---

## 2. Root Build, Configuration & Generated Folders

| File / Folder | What It Does |
| :--- | :--- |
| **`pom.xml`** | **Maven Project Object Model.** Configures Java 17 compilation, declares dependencies (**JUnit 5** for tests, **Mockito** for integration mocking, **Selenium WebDriver** for browser UI testing), configures **Maven Surefire** to run JUnit 5 (including JDK 23 ByteBuddy flags for Mockito), and configures **JaCoCo** to generate code coverage reports on `mvn test`. |
| **`README.md`** | Main documentation displayed on GitHub explaining the project structure, prerequisites, how to run `mvn test`, and where to open the JaCoCo coverage report (`target/site/jacoco/index.html`). |
| **`.gitignore`** | Tells Git which files **not** to track or push—specifically Maven build outputs (`target/`), IDE folders (`.idea/`, `.vscode/`, `*.iml`), and OS clutter (`.DS_Store`, `Thumbs.db`). |
| **`.git/`** *(hidden)* | Git's internal database storing commit history, branches (`main`, `feature/ui-and-integration-testing`), and the remote GitHub link (`https://github.com/HEldomiri-2006/SW-Testing.git`). Never edit manually. |
| **`target/`** *(auto-generated)* | Created by Maven whenever you run `mvn test` or `mvn test-compile`. Contains compiled `.class` files (`target/classes/`, `target/test-classes/`), Surefire test logs (`target/surefire-reports/`), and the **JaCoCo HTML coverage report** (`target/site/jacoco/index.html`). Ignored by Git. |
| **`.github/`** | Auto-generated tooling metadata (`modernize/java-upgrade/` hooks/logs from IDE/agent Java upgrade tooling). Not part of the banking Java application or tests. |

---

## 3. Production Application Code (`src/main/`)

Everything inside `src/main/` is the **banking system itself** (the System Under Test).

### 3.1 Java Classes (`src/main/java/com/bank/`)

| File | Layer / Role | What It Does |
| :--- | :--- | :--- |
| **`Account.java`** | Domain Model | Represents **one bank account** (`accountNumber`, `balance`, `status`). Enforces core rules for `deposit(amount)`, `withdraw(amount)`, `transfer(targetAccount, amount, transferLimit)`, and `updateStatus(trigger)` (`Verify`, `Violation`, `AdminAction`, `Appeal`). |
| **`AccountService.java`** | Service Layer | Manages the **collection of all accounts** in a `List<Account>`. Provides `addAccount(account)`, `findAccount(accountNumber)`, `processDeposit(accountNumber, amount)`, and `processWithdrawal(accountNumber, amount)`. |
| **`ClientController.java`** | Controller Layer | Bridges the GUI and `AccountService`. Exposes `handleDeposit(...)`, `handleWithdrawal(...)`, and `handleTransfer(...)` (enforcing `dailyTransferLimit = 1000.0`) and returns human-readable GUI notification messages (e.g., `"Deposit successful"`). |
| **`TransactionProcessor.java`** | Validation / Rules Helper | Contains `validateTransactionMetrics(amount, balance, status, creditScore)` with multiple decision branches (`Closed`, `amount <= 0`, `Suspended && amount > 100.0`, `creditScore < 600 && amount > 500.0`), specifically designed for **White-Box Testing & Control Flow Graphs**. |
| **`CreditScoreService.java`** | TDD New Feature | Implements the new **"Client Credit Score Check"** feature built via TDD (Member 6). Validates score range (`300–850`), blocks `Closed`/`Suspended` accounts, approves verified low-value (`<= 500`) or high-score (`>= 600`) requests, and stores denial messages. |

### 3.2 Web GUI Pages (`src/main/resources/gui/`)

| File | What It Does |
| :--- | :--- |
| **`login.html`** | **Page 1 — Login & Role Selection.** Validates Client ID (`ACC-XXXX`), Password/PIN (4–8 alphanumeric characters), and Role (`Client` vs. `Administrator`), shows inline error messages in `#login-error`, and redirects `Client → dashboard.html` or `Administrator → admin.html`. |
| **`dashboard.html`** | **Page 2 — Client Account Dashboard.** Displays read-only Client Name, Account Number, currency-formatted Balance, and a dynamic color-coded Status Badge (**Green** `Verified`, **Orange** `Suspended`, **Red** `Closed`). Locks buttons by state, validates inputs, enforces the `$1,000.00` transfer limit, updates `#notification-box`, shows `#statement-panel`, and reads admin updates from `localStorage`. |
| **`admin.html`** | **Page 3 — Admin Approval & Account Management.** Displays a table of client accounts with `Verify`, `Suspend`, `Appeal`, and `Close` buttons, enforces the State Transition Matrix (blocking illegal transitions like `Appeal` on `Closed`), logs every action in `#audit-log`, and syncs account status changes to `dashboard.html` via `localStorage`. |

---

## 4. Automated Test Suites (`src/test/java/com/bank/`)

Every subfolder under `src/test/java/com/bank/` corresponds to one specific **testing technique** in the course rubric:

| Folder & File | Testing Technique | Owner | Current Status | What It Tests |
| :--- | :--- | :---: | :---: | :--- |
| **`blackbox/AccountBlackBoxTest.java`** | Black-Box Testing (Section A — EP & BVA) | Member 1 | Starter skeleton | Tests `Account` from inputs/outputs only using Equivalence Partitioning and Boundary Value Analysis. |
| **`whitebox/AccountWhiteBoxTest.java`** | White-Box Testing (Section B — Branch Coverage) | Member 2 | Starter skeleton | Tests internal decision branches of `Account.deposit()` and `Account.withdraw()` to achieve 100% branch coverage. |
| **`whitebox/TransactionProcessorTest.java`** | White-Box Testing (Section B — Branch/Path Coverage) | Member 2 | Starter skeleton | Tests every branch and decision path inside `TransactionProcessor.validateTransactionMetrics(...)`. |
| **`mutation/AccountMutationTestSuite.java`** | Mutation Testing (Tasks 1–4) | Member 3 | Starter skeleton | Core JUnit suite executed against `Account.java` and all 6 mutants (`M1`–`M6`) to kill mutants and compute Mutation Score. |
| **`state/AccountStateTest.java`** | State-Based Testing (Section D) | Member 4 | Starter skeleton | Tests valid lifecycle transitions (`Unverified → Verified → Suspended → Verified → Closed`), illegal transitions, and state-restricted actions. |
| **`integration/BankingIntegrationTest.java`** | Integration Testing (Mockito + End-to-End) | **Member 5 (You)** | **Complete (15 tests passing)** | **Group A (`IT01–IT06`):** Top-down Mockito stub/mock tests of `ClientController ↔ AccountService ↔ Account`. **Group B (`IT07–IT15`):** Real end-to-end flows across all 3 classes. |
| **`ui/DashboardUITest.java`** | UI Testing (Section C — Selenium WebDriver) | **Member 5 (You)** | **Complete (12 tests passing)** | Launches headless Chrome/Edge to test `login.html` (`UI01–UI03`), `dashboard.html` (`UI04–UI10`), and `admin.html` + live lockout (`UI11–UI12`), saving proof screenshots. |
| **`tdd/CreditScoreServiceTest.java`** | Test-Driven Development (Section E) | Member 6 | **Complete (8 tests passing)** | Tests `CreditScoreService` rules written test-first: closed/suspended rejection, `< 300` / `> 850` exceptions, and amount/score approval logic. |

---

## 5. Mutation Testing Folder (`mutants/`)

**Why is `mutants/` placed OUTSIDE `src/`?**  
Because each mutant is a modified copy of `Account.java`. If it were inside `src/main/java/`, Maven would fail to compile due to duplicate `com.bank.Account` class definitions.

| Folder | Purpose |
| :--- | :--- |
| **`mutants/M1_DepositBoundary/`** | Mutant 1: Deposit boundary change (`amount <= 0` → `amount < 0`). |
| **`mutants/M2_DepositStatus/`** | Mutant 2: Deposit status check removed (`Closed` check deleted). |
| **`mutants/M3_DepositCalc/`** | Mutant 3: Deposit calculation bug (`balance += amount` → `balance -= amount`). |
| **`mutants/M4_WithdrawBoundary/`** | Mutant 4: Withdrawal boundary change (`amount > balance` → `amount >= balance`). |
| **`mutants/M5_WithdrawStatus/`** | Mutant 5: Withdrawal status check removed (`Suspended` check deleted). |
| **`mutants/M6_WithdrawCalc/`** | Mutant 6: Withdrawal calculation bug (`balance -= amount` → `balance += amount`). |
| **`.gitkeep`** *(inside each folder)* | Empty placeholder file so Git tracks the folder before Member 3 places their mutated `Account.java` files inside. |

---

## 6. Documentation, Bug Reports & Evidence (`docs/`)

| File / Folder | What It Does |
| :--- | :--- |
| **`docs/2_Control_Flow_Graphs/`** | Placeholder folder (with `.gitkeep`) where Member 2 exports draw.io Control Flow Graph diagrams (PNG/PDF) for `Account` and `TransactionProcessor`. |
| **`docs/4_UI_Bug_List.md`** | **Required Grading Artifact (Member 5).** Bullet-format UI/UX bug report documenting `BUG-01` through `BUG-08` (starter HTML & PDF mockup defects) with before-fix screenshots, remediation notes, and post-fix Selenium verification screenshots. |
| **`docs/5_UI_Integration_Test_Cases.md`** | **Structured Test Case Tables (Member 5).** Contains Table 1 (14-point Manual UI/UX Checklist), Table 2 (Selenium UI test cases `UI01–UI12`), and Integration test case tables ready to include in the team's Master Test Case Document. |
| **`docs/member5_presentation_slides.md`** | Ready-to-use presentation slide bullet points, recommended screenshots, and speaker notes to hand over to Member 6 for the Final Presentation. |
| **`docs/ui_screenshots/`** | Folder containing 6 visual proof PNGs embedded in `docs/4_UI_Bug_List.md`:<br>• `bug01_starter_dashboard_missing_controls.png` — Before-fix starter dashboard defect<br>• `bug02_starter_login_missing_error_handling.png` — Before-fix starter login defect<br>• `ui_login_validation.png` — Verified login Client ID error (`UI01`)<br>• `ui_dashboard_suspended.png` — Verified Orange `Suspended` badge + disabled buttons (`UI07`)<br>• `ui_dashboard_closed.png` — Verified Red `Closed` badge + all transaction buttons disabled (`UI08`)<br>• `ui_admin_illegal_transition_blocked.png` — Verified Admin blocking `Closed → Appeal` + Audit Log (`UI11`) |
| **`docs/code_explanations/`** | Per-file study notes (`Account_explained.md`, `AccountService_explained.md`, `ClientController_explained.md`, `BankingIntegrationTest_explained.md`, `DashboardUITest_explained.md`, `login_html_explained.md`, `dashboard_html_explained.md`, `admin_html_explained.md`, plus `AccountRepository_explained.md` which documents the earlier repository interface before syncing with `origin/main`). |

---

## 7. Course Reference Files & Personal Study Guides

These files sit in your workspace (and some copies are currently at the root of `SW-Testing/` on your branch) as **reference materials and study guides**—they are **not** compiled by Maven:

| File | What It Is |
| :--- | :--- |
| **`term_project_Fall_2026.pdf`** | Official Term Project description PDF from Dr. Islam El-Maddah (specifications, GUI mockups, state diagrams, Java snippets, deliverables, and grading weights). |
| **`term_project_Fall_2026.md`** | Plain Markdown text export of `term_project_Fall_2026.pdf` for quick searching. |
| **`Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`** | Detailed supplementary Word guidelines covering exact Login validation messages, Dashboard colors, Admin workflow, and `$1,000.00` transfer limit rules. |
| **`BankingSystemCodePackage.java`** | Instructor's single-file reference package showing the combined `Account`, `AccountService`, `ClientController`, and `TransactionProcessor` classes. |
| **`banking_testing_project_guide.md`** | High-level 6-member roadmap dividing the term project across Members 1–6. |
| **`member5_ui_integration_guide.md`** | Step-by-step workflow checklist created for Member 5 (UI & Integration Testing). |
| **`tailored_ui_integration_implementation_plan.md`** & **`ui_and_integration_testing_action_plan.md`** | Planning documents detailing how Member 5's UI pages and tests were designed. |
| **`integration_and_ui_testing_explained.md`** *(in outer `sw testing/` folder)* | Up-to-date study guide explaining how your Mockito integration tests (`IT01–IT15`) and Selenium UI tests (`UI01–UI12`) work after syncing with `origin/main`. |
| **`project_files_and_folders_explained.md`** *(this file, in outer `sw testing/` folder)* | Master map explaining every folder and file in the project. |

> **Tip Before Opening a Pull Request to `main`:** When merging `feature/ui-and-integration-testing` into `main`, keep the repo clean by making sure you only merge your project code (`src/`), Maven config (`pom.xml`), and official deliverables (`docs/`), and consider removing temporary/personal planning docs or `.github/modernize` logs from your branch if your teammates don't want them on `main`.
