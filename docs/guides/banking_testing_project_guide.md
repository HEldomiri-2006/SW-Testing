# Software Testing Term Project — Complete Step-by-Step Guide

**Courses:** CSE341, CSE338, CSE225 (Fall 2026)  
**Instructor:** Dr. Islam El-Maddah  
**Project Title:** Designing and Executing Tests for a Banking System  

---

## 1. Project Overview (In Simple Words)

You are acting as a **Quality Assurance (QA) Engineering Team** testing a simplified banking system. The system includes:
- Client onboarding and profile management
- Deposit, withdrawal, and transfer functionalities
- Admin approval workflows
- State-based transitions for account statuses (`Unverified` $\rightarrow$ `Verified` $\rightarrow$ `Suspended` $\rightarrow$ `Closed`, plus `Appeal` from `Suspended` back to `Verified`)

Your team will test the provided code and UI using **Black-Box Testing**, **White-Box Testing**, **Mutation Testing**, **UI & Integration Testing**, **State-Based Testing**, and build one brand-new feature (**Client Credit Score Check**) using **Test-Driven Development (TDD)**.

### Grading Breakdown
| Component | Weight |
| :--- | :---: |
| TDD Implementation (Section E) | **25%** |
| State-Based Testing (Section D) | **20%** |
| Black & White Box Tests (Sections A & B) | **15%** |
| UI Testing (Section C) & Integration | **15%** |
| Documentation & Creativity | **15%** |
| Mutation Testing (Tasks 1–4) | **10%** |

---

## 2. Phase 0: Shared Setup (Everyone Does This First)

Before splitting into individual tasks, every team member must set up the exact same environment so all code runs without errors.

### Step 0.1: Install Required Tools
1. **Java JDK (Version 17 or 21):** Download and install from [Adoptium (Temurin)](https://adoptium.net/). Verify by opening a terminal and typing `java -version`.
2. **IDE (Code Editor):** Install **VS Code** (with the *Extension Pack for Java* installed) **OR** **IntelliJ IDEA Community Edition** (recommended because it has built-in Maven, JUnit, and coverage support).
3. **Maven:** Included automatically with IntelliJ IDEA. If using VS Code, install Apache Maven and verify with `mvn -version`.
4. **Git & GitHub:** Create one shared GitHub repository for the team so everyone can push their code and documents.
5. **Diagramming Tool:** Use [draw.io (diagrams.net)](https://app.diagrams.net/) (free, browser-based) for Control Flow Graphs and State Diagrams.
6. **Documentation Tools:** Google Sheets / Excel (for tables), Google Docs / Word (for reports), PowerPoint / Canva (for the final presentation).

### Step 0.2: Create the Shared Repository Structure
**Member 1** creates the Maven project and pushes this exact folder structure to GitHub. Every other member clones it:

```text
banking-testing-project/
├── pom.xml                                  # Configures JUnit 5, Mockito, JaCoCo, Selenium
├── src/
│   ├── main/
│   │   ├── java/com/bank/
│   │   │   ├── Account.java                 # Provided Account class
│   │   │   ├── AccountService.java          # Provided service class
│   │   │   ├── ClientController.java        # Provided controller class
│   │   │   ├── TransactionProcessor.java    # Provided transaction class
│   │   │   └── CreditScoreService.java      # New TDD feature (Member 6)
│   │   └── resources/gui/                   # Provided HTML/GUI files
│   └── test/
│       └── java/com/bank/
│           ├── blackbox/                    # Member 1
│           ├── whitebox/                    # Member 2
│           ├── mutation/                    # Member 3
│           ├── state/                       # Member 4
│           ├── ui/                          # Member 5
│           ├── integration/                 # Member 5
│           └── tdd/                         # Member 6
├── mutants/                                 # Member 3 (6 mutant copies of Account.java)
└── docs/                                    # All tables, diagrams, reports, and slides
```

---

## 3. Team Division (6 Members)

| Member | Assigned Role & Sections | Core Deliverables |
| :--- | :--- | :--- |
| **Member 1** | **Project Setup & Black-Box Testing (Section A)** | Repo setup (`pom.xml`), EP & BVA tables, Black-Box JUnit tests, Master Test Case Document |
| **Member 2** | **White-Box Testing (Section B) & Coverage** | Control Flow Graphs (CFGs), 100% branch coverage tests for `Account` & `TransactionProcessor`, JaCoCo Coverage Report (PDF) |
| **Member 3** | **Mutation Testing (Tasks 1–4)** | Core JUnit suite for `Account`, 6+ documented mutants, Mutant execution table, Mutation Score calculation |
| **Member 4** | **State-Based Testing (Section D)** | State transition scenarios, State Transition Matrix, JUnit tests for valid & illegal state transitions |
| **Member 5** | **UI Testing (Section C) & Integration Testing** | UI checklists / Selenium tests, UI Bug List with screenshots, Integration tests (GUI $\rightarrow$ Controller $\rightarrow$ Account with Mockito) |
| **Member 6** | **TDD Feature (Section E) & Presentation Lead** | "Client Credit Score Check" Test Plan, TDD tests-first, Stub + Full code, Narrative TDD Summary, Final Presentation coordination |

---

## 4. Detailed Step-by-Step Instructions Per Member

---

### Member 1: Project Setup & Black-Box Testing (Section A)

**Goal:** Set up the project for the team, then test the banking system purely from the outside (inputs and expected outputs) without relying on internal code structure.

#### Step 1: Initialize the Project
1. Create a new Maven project named `banking-testing-project`.
2. Add dependencies to `pom.xml` for **JUnit 5** (`junit-jupiter`), **Mockito** (`mockito-core`), and the **JaCoCo** Maven plugin (for Member 2's coverage report).
3. Copy the provided `Account.java`, `ClientController.java`, `TransactionProcessor.java`, `AccountService.java`, and any provided HTML/GUI files into `src/main/`.
4. Push to GitHub and confirm all 6 members can run `mvn test`.

#### Step 2: Equivalence Partitioning (EP)
Group inputs into valid and invalid classes so you test one representative value from each class:
- **Deposits:**
  - Invalid Partition 1: Negative numbers (e.g., `-100`) $\rightarrow$ Expected: `false`
  - Invalid Partition 2: Zero (`0`) $\rightarrow$ Expected: `false`
  - Valid Partition: Positive numbers (e.g., `100`) when account is `Verified` $\rightarrow$ Expected: `true`
  - Invalid State Partition: Positive deposit when account is `Closed` $\rightarrow$ Expected: `false`
- **Withdrawals:**
  - Valid Partition: Amount $\le$ balance when `Verified` (e.g., balance `1000`, withdraw `50`) $\rightarrow$ Expected: `true`
  - Invalid Partition: Overdraft / Amount $>$ balance (e.g., balance `100`, withdraw `500`) $\rightarrow$ Expected: `false`
  - Invalid State Partition: Withdrawal when `Suspended` or `Closed` $\rightarrow$ Expected: `false`
- **Transfers:**
  - Validate behavior against requirements (e.g., transfer within limit vs. exceeding transfer limit, invalid recipient, insufficient funds).

#### Step 3: Boundary Value Analysis (BVA)
Test the exact edges where bugs hide:
- Deposit boundaries: `-0.01`, `0.00`, `0.01`
- Withdrawal boundaries (assuming balance = `1000.00`): `999.99`, `1000.00`, `1000.01`
- Transfer limit boundaries (if limit is $L$): $L - 1$, $L$, $L + 1$

#### Step 4: Write Tests & Tables
1. Create `src/test/java/com/bank/blackbox/AccountBlackBoxTest.java` and code every EP and BVA case in JUnit 5 (including the sample cases `BB01`, `BB02`, `BB03`).
2. Create `docs/1_BlackBox_Test_Cases.xlsx` with columns: `Test Case ID | Technique (EP/BVA) | Input | Precondition | Expected Output | Actual Output | Status (Pass/Fail) | Notes`.

---

### Member 2: White-Box Testing (Section B) & Code Coverage

**Goal:** Inspect the internal code of `Account.java` (`deposit()`, `withdraw()`) and `TransactionProcessor.java` to ensure every branch, loop, and decision path is executed and verified.

#### Step 1: Analyze the Code Structure
Read `Account.java` and `TransactionProcessor.java` line by line and list every:
- `if` / `else` condition (e.g., `status.equals("Closed")`, `amount <= 0`, `status.equals("Suspended")`, `amount > balance`)
- Loops (`for`, `while`) and edge cases (0 iterations, 1 iteration, multiple iterations)

#### Step 2: Draw Control Flow Graphs (CFGs)
1. Open [draw.io](https://app.diagrams.net/).
2. Draw a **Control Flow Graph** for:
   - `Account.deposit()`
   - `Account.withdraw()`
   - Key methods in `TransactionProcessor`
3. Use circles/rectangles for statements, diamonds for decision points (`if`/loops), and labeled arrows (`True` / `False`) showing every possible execution path.
4. Export each diagram as PNG/PDF into `docs/2_Control_Flow_Graphs/`.

#### Step 3: Write Unit Tests for 100% Branch Coverage
1. Create `src/test/java/com/bank/whitebox/AccountWhiteBoxTest.java` and `TransactionProcessorTest.java`.
2. Write JUnit tests that force every `True` and `False` branch to execute, specifically covering:
   - Suspended account checks
   - Negative and zero amount handling
   - Overdraft conditions
   - Every branch/loop in `TransactionProcessor`
3. Add short comments (coverage annotations) above each test explaining which branch/path it covers (e.g., `// Covers Branch: status == "Closed" -> True`).

#### Step 4: Generate & Export the Code Coverage Report
1. Run `mvn clean test jacoco:report` in the terminal.
2. Open `target/site/jacoco/index.html` in your web browser.
3. Verify that **Branch Coverage** for `deposit()` and `withdraw()` is **100%**. If anything is red or yellow, add a test to cover the missed branch and re-run.
4. Print/Save the JaCoCo HTML report as a PDF: `docs/3_Code_Coverage_Report.pdf`.

---

### Member 3: Mutation Testing (Tasks 1–4)

**Goal:** Prove that your JUnit test suite is strong enough to detect real bugs by intentionally injecting small bugs (mutants) into `Account.java` and checking if the tests catch them.

#### Step 1: Task 1 — Develop the Original JUnit Test Suite (4 marks)
Create `src/test/java/com/bank/mutation/AccountMutationTestSuite.java` testing `deposit()` and `withdraw()`. Your suite **MUST** include all of the following:
1. A valid deposit and a valid withdrawal.
2. A zero (`0`) and a negative (`-50`) deposit.
3. A withdrawal greater than the available balance.
4. A withdrawal from a `Suspended` account.
5. A deposit and a withdrawal from a `Closed` account.
6. A withdrawal equal to the exact available balance.
7. Verification of `account.getBalance()` using `assertEquals(...)` after **every single operation**.

Run the suite against the **original** `Account.java` and confirm 100% of tests pass. Document all test cases in a table with columns: `Test ID | Inputs | Preconditions | Expected Result | Actual Result`.

#### Step 2: Task 2 — Create At Least 6 Mutants (6 marks)
Create 6 separate folders inside `mutants/` (e.g., `mutants/M1_DepositBoundary/Account.java`). In each copy, make **only ONE small change** to the original `Account.java`:
- **M1 (Deposit boundary):** Change `amount <= 0` to `amount < 0`
- **M2 (Deposit status check):** Remove the `status.equals("Closed")` check
- **M3 (Deposit calculation):** Change `balance += amount` to `balance -= amount`
- **M4 (Withdrawal boundary):** Change `amount > balance` to `amount >= balance`
- **M5 (Withdrawal status check):** Remove the `status.equals("Suspended")` check
- **M6 (Withdrawal calculation):** Change `balance -= amount` to `balance += amount`

For **each mutant**, document these 4 required items in a table:
1. Original statement
2. Mutated statement
3. Defect the mutation represents
4. Specific test input that should detect the change

#### Step 3: Task 3 — Kill the Mutants (5 marks)
Repeat this exact process for M1 through M6 (one at a time):
1. Temporarily replace `src/main/java/com/bank/Account.java` with Mutant `Mx`.
2. Run `mvn test -Dtest=AccountMutationTestSuite`.
3. Record the result:
   - **Killed:** At least one test failed (your test caught the bug!).
   - **Survived:** All tests still passed (your test suite missed the bug).
   - **Equivalent:** The mutation cannot change observable behavior for any valid input (Note: if you claim a mutant is Equivalent, you **must** write a clear justification).
4. Restore the original `Account.java` before testing the next mutant.
5. Fill out the required results table: `Mutant | Test Input | Original Result | Mutant Result | Outcome (Killed/Survived/Equivalent)`.

#### Step 4: Task 4 — Calculate the Mutation Score (5 marks)
Use the exact formula from the project description and show your full calculation:

$$\text{Mutation Score} = 100 \times \frac{\text{Killed Mutants}}{\text{Total Mutants} - \text{Equivalent Mutants}}$$

Save all Mutation Testing tables and calculations in `docs/4_Mutation_Testing_Report.docx` (or `.pdf`).

---

### Member 4: State-Based Testing (Section D)

**Goal:** Verify that accounts only move between allowed states and only allow permitted actions in each state.

#### Step 1: Map Out All States and Transitions
Review the provided State Diagram and rules:
- **States:** `Unverified`, `Verified`, `Suspended`, `Closed`
- **Valid Transitions:**
  - `Unverified` $\xrightarrow{\text{Verify}}$ `Verified`
  - `Verified` $\xrightarrow{\text{Violation}}$ `Suspended`
  - `Suspended` $\xrightarrow{\text{Appeal}}$ `Verified`
  - `Verified` / `Suspended` $\xrightarrow{\text{AdminAction}}$ `Closed`
- **Allowed vs. Illegal Actions:**
  - `Verified`: Allowed = Deposit, Withdraw, Transfer, View Statement
  - `Suspended`: Allowed = View only | Illegal = Withdraw, Transfer
  - `Closed`: Allowed = View only | Illegal = Deposit, Withdraw, Transfer

#### Step 2: Design the State Transition Matrix
Create `docs/5_State_Transition_Matrix.xlsx` with:
- **Rows:** Current State (`Unverified`, `Verified`, `Suspended`, `Closed`)
- **Columns:** Events / Actions (`Verify`, `Violation`, `Appeal`, `AdminAction`, `Deposit`, `Withdraw`, `Transfer`, `View Statement`)
- **Cells:** Expected Next State + Expected Result (e.g., *"Stays Closed; Deposit returns false"* or *"Transitions to Verified; Appeal succeeds"*).

#### Step 3: Write State-Based Test Scenarios & JUnit Tests
1. Create `src/test/java/com/bank/state/AccountStateTest.java`.
2. Write JUnit tests for:
   - Full valid lifecycle (`Unverified` $\rightarrow$ `Verified` $\rightarrow$ `Suspended` $\rightarrow$ `Verified` via Appeal $\rightarrow$ `Closed`).
   - Illegal actions (e.g., trying to deposit in `Closed`, trying to withdraw in `Suspended`).
   - Illegal transitions (e.g., trying to `Appeal` from `Closed` to reopen a closed account).

---

### Member 5: UI Testing (Section C) & Integration Testing

**Goal:** Verify the visual user interface (buttons, labels, error messages) and test how the GUI, Controller, and Account service work together end-to-end.

#### Step 1: UI Testing (Section C)
Inspect the provided GUI screenshots and/or HTML files (`login.html`, `dashboard.html`, transaction pages):
1. **Functional Checks to Test:**
   - **Status Label:** Does it properly render `Verified`, `Suspended`, or `Closed`?
   - **State-Dependent Buttons:** Are `Withdraw` and `Transfer` disabled when status is `Suspended`? Are `Deposit`, `Withdraw`, and `Transfer` disabled when `Closed`?
   - **Input Validation Errors:** What happens if the user enters text (`"abc"`), empty input, or negative numbers (`-50`) into the amount box? Does the notification box show a clear error?
   - **UX Errors:** Check for typos, misaligned buttons, missing labels, or unclear messages (e.g., on the sample GUI, check if `"Deposit successful"` stays visible even after a failed action).
2. **Execution (Choose One or Both):**
   - **Automated (Selenium):** Create `src/test/java/com/bank/ui/DashboardUITest.java` using Selenium WebDriver (e.g., `assertFalse(transferButton.isEnabled())` when Suspended).
   - **Manual Checklist:** Create a structured checklist testing every UI element across all account states.
3. **Create the UI Bug List:** Save `docs/6_UI_Bug_List.md` (or `.pdf`) in **bullet format**, including **screenshots** and notes for every UI/UX issue found.

#### Step 2: Integration Testing
Simulate the full flow: **GUI $\rightarrow$ `ClientController` $\rightarrow$ `AccountService` / `Account` methods**:
1. Create `src/test/java/com/bank/integration/BankingIntegrationTest.java`.
2. Use **Mockito** to mock external layers (like a database or notification service) where needed.
3. Test end-to-end scenarios:
   - User clicks Deposit $\rightarrow$ `ClientController` validates input $\rightarrow$ calls `Account.deposit()` $\rightarrow$ balance updates $\rightarrow$ GUI notification returns `"Deposit successful"`.
   - User clicks Withdraw while `Suspended` $\rightarrow$ `ClientController` calls `Account.withdraw()` $\rightarrow$ returns `false` $\rightarrow$ GUI notification returns an error message.

---

### Member 6: TDD Implementation (Section E) & Final Presentation Lead

**Goal:** Implement the new **"Client Credit Score Check"** feature strictly following Test-Driven Development (25% of the grade!), and coordinate the final slides.

#### Step 1: Write the Test Plan (Before Any Code)
Define the rules and expected behavior for **Client Credit Score Check** in `docs/7_TDD_Summary.docx`:
- Valid credit score range: `300` to `850` (anything outside throws an exception or returns `"Invalid Score"`).
- Example approval tiers:
  - `700 – 850` $\rightarrow$ `"Approved"` (Eligible for loans/credit)
  - `600 – 699` $\rightarrow$ `"Manual Review"` (Requires admin approval)
  - `300 – 599` $\rightarrow$ `"Rejected"` (High risk)
- Account state rule: If account is `Closed` or `Suspended`, credit check is blocked (`"Not Eligible"`).

#### Step 2: TDD Cycle — Red, Green, Refactor
1. **Write Stub Code First:** Create `src/main/java/com/bank/CreditScoreService.java` with empty method signatures (returning `null` or `false`) so the project compiles. *Save a copy/screenshot of this stub code for your report.*
2. **RED (Write Failing Tests First):** Create `src/test/java/com/bank/tdd/CreditScoreServiceTest.java` and write JUnit tests for every rule in your Test Plan. Run `mvn test -Dtest=CreditScoreServiceTest` and verify they **FAIL**. *(Take a screenshot of the failing tests as proof of TDD!)*
3. **GREEN (Write Full Implementation):** Implement the logic inside `CreditScoreService.java` until all tests **PASS**. *(Take a screenshot of the passing tests!)*
4. **REFACTOR:** Clean up the code (remove duplication, improve naming) and re-run tests to make sure they still pass.

#### Step 3: Write the Narrative TDD Summary Report
In `docs/7_TDD_Summary.pdf`, include:
- The Test Plan & Expected Behavior
- Stub code vs. Full implementation
- Screenshots of Red $\rightarrow$ Green test runs
- A short narrative explaining your thought process and key learning points from writing tests before code.

#### Step 4: Coordinate the Final Presentation
Collect a 1–2 slide summary from Members 1–5 and assemble `docs/8_Final_Presentation.pptx` (or an Infographic) summarizing all testing types, coverage numbers, mutation score, UI bugs found, and TDD results.

---

## 5. Final Submission Checklist

Before submitting, verify that your team has **all 5 required reporting artifacts** plus the complete codebase:

- [ ] **Complete Java Project** (all source code, JUnit tests for A–E, Mockito integration tests, and the `mutants/` folder)
- [ ] **Test Case Documents** (Structured Tables for Black-Box EP/BVA, White-Box, Mutation Tasks 1–4, and State Transition Matrix)
- [ ] **Code Coverage Report** (PDF or Text export from JaCoCo)
- [ ] **UI Bug List** (Bullet format with screenshots and notes)
- [ ] **TDD Summary** (Narrative report with Test Plan, stub + full code, and learning points)
- [ ] **Final Presentation** (Slides or Infographic summarizing all testing types and findings)