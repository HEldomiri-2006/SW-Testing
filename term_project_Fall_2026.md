# **Software Testing validation and verification** 

CSE341, CSE338, CSE225 

Fall 2026 

Dr Islam El-Maddah 

# **Term Project** 

# **Designing and Executing Tests for a Banking System** 

# **Overview** 

Students will test a simplified banking software that includes: 

- **Client onboarding and profile management** 

- **Deposit, withdrawal, transfer functionalities** 

- **Admin approval workflows** 

- **State-based transitions for account statuses** They will apply **black-box, whitebox, UI, state diagram-based testing** , and simulate **TDD** for selected modules. 

# **Part 1: Provided Artifacts** 

Students will receive: 

- **GUI Screenshots or basic HTML files** for login, account dashboard, transaction 

- pages 

- **Code snippets** in Java/Python for: 

   - ClientController 

   - TransactionProcessor 

   - AccountService 

- **Integration knowledge** about how modules link (e.g., controller calls service, 

- database updates) 

- **State Diagram** showing client states: Unverified → Verified → Suspended → 

- Closed 

**Sample GUI Screen (Text Description)** 

**Imagine the Client Dashboard GUI with these elements:** 

- **Text fields: Client Name, Account Number, Balance** 

- **Buttons: Deposit, Withdraw, Transfer, View Statement** 

- **Status Label: shows Verified, Suspended, Closed** 

- **Notification box: shows success/failure messages** 

**Students can test UI input validation, button visibility, and state-dependent behavior (e.g. transfer disabled when “Suspended”).** 

## **State Diagram: Account Lifecycle** 



<!-- Start of picture text -->
Client Account<br>Client Name: John Doe<br>Account Number: 123456789<br>Balance $1,000.00<br>Deposit successful<br>Deposit Withdraw<br>Transfer View Statement<br><!-- End of picture text -->



<!-- Start of picture text -->
Unverified<br>Verify<br>Verified<br>AdminAction<br>Violation<br>Closed<br><!-- End of picture text -->

# **Transitions:** 

- **Verify → Verified** 

- **Violation → Suspended** 

- **AdminAction → Closed** 

- **Appeal → Verified (from Suspended)** 

**Tests can target illegal transitions (e.g. trying to deposit in “Closed” state) and statedependent feature access.** 



<!-- Start of picture text -->
Client Account Unverified<br>Client Name John Doe<br>Violation<br>Account Number 123456789<br>Balance $1,000.00<br>(Suspended)<br>Verified<br>Appeal<br>Deposit Withdraw Transfer Admin Action<br>View Statement.<br>Closed<br>Deposit successful.<br><!-- End of picture text -->

# **Sample Java Code (To Be Tested)** 

**public class Account {** 

**private double balance;** 

**private String status; // "Verified", "Suspended", "Closed"** 

**public Account(double initialBalance, String initialStatus) {** 

**this.balance = initialBalance;** 

**this.status = initialStatus; }** 

**public boolean deposit(double amount) {** 

**if (status.equals("Closed") || amount <= 0) return false;** 

**balance += amount;** 

**return true;** 

**}** 

## **public boolean withdraw(double amount) {** 

**if (status.equals("Closed") || status.equals("Suspended")) return false; if (amount > balance) return false;** 

**balance -= amount;** 

**return true;** 

**}** 

**public double getBalance() {** 

**return balance;** 

## **}** 

## **public void setStatus(String status) {** 

## **this.status = status;** 

- **}** 

- **}** 

# **Testing Targets** 

## **Black-Box Testing** 

|**Test Case ID**|**Input**|**Expected Output**|**Notes**|
|---|---|---|---|
|**BB01**|**deposit(-100)**|**false**|**Invalid amount**|
|**BB02**|**withdraw(50)**|**true if balance ≥ 50**|**Blocked if suspended**|
|**BB03**|**withdraw(500)**|**false**|**Overdraft prevention**|



**Use Equivalence Partitioning:** 

- **Negative deposit → invalid** 

- **Valid deposit → success** 

- **Deposit in “Closed” → fail** 

## **White-Box Testing** 

- **Test coverage of deposit() and withdraw() paths.** 

- **Create a Control Flow Graph for branching logic.** 

- **Aim for 100% branch coverage including:** 

   - **Suspended account checks** 

   - **Negative amount handling** 

   - **Overdraft conditions** 

## **UI Testing** 

**Functional checks for:** 

- **Proper rendering of status label** 

- **Buttons disabled based on state** 

- **Input validation errors displayed** 

**Optionally simulate with Selenium (e.g., assertTrue(button.isEnabled())).** 

# **Mutation Testing** 

Task 1. Develop the original test suite (4 marks) 

Using JUnit, write test cases for deposit() and withdraw(). 

Your test suite must include: 

- A valid deposit and a valid withdrawal. 

- A zero and a negative deposit. 

- A withdrawal greater than the available balance. 

- A withdrawal from a Suspended account. 

- A deposit and a withdrawal from a Closed account. 

- A withdrawal equal to the available balance. 

- Verification of the account balance after each operation. 

Deliverable: JUnit test code and a table of inputs, preconditions, expected results, and actual results. 

Task 2. Create mutants (6 marks) 

Manually create at least six mutants by making one small change at a time to the original code. 

The following are examples of mutation operators you may consider. They are suggestions, not the complete answer. 

|Mutant<br>ID|Mutation target|Example mutation|
|---|---|---|
|M1|Deposit boundary|Change amount <= 0 to amount < 0|
|M2|Deposit status check|Remove the Closed-status check|
|M3|Deposit calculation|Change balance += amount to balance -=<br>amount|
|M4|Withdrawal boundary|<sup>Change amount > balance to amount >=</sup><br>balance|
|M5|Withdrawal status<br>check|Remove the Suspended-status check|
|M6|Withdrawal<br>calculation|Change balance -= amount to balance +=<br>amount|



For each mutant: 

1. Identify the original statement. 

2. Write the mutated statement. 

3. State the defect the mutation represents. 

4. Identify a test input that should detect the change. 

Task 3. Kill the mutants (5 marks) 

Execute your JUnit test suite against the original program and each mutant. 

Complete the following table. 

|Mutant Test input Original result Mutant result Outcome|
|---|



|M1<br>M2<br>M3|
|---|
|M4<br>M5<br>M6|



Classify each mutant as: 

- Killed: At least one test detects a difference. 

- Survived: All executed tests pass against the mutant. 

- Equivalent: The mutation does not change observable behavior for the relevant specification and input domain. 

Note: A surviving mutant is not necessarily equivalent. You must justify any claim that a mutant is equivalent. 

Task 4. Calculate the mutation score (5 marks) 

Calculate the mutation score for your test suite using: 

Mutation Score= 100*Killed Mutants/(Total Mutants-Equivalent Mutants) 

# **State-Based Testing** 

|**State**|**Allowed Actions**|**Illegal Actions**|
|---|---|---|
|**Verified**|**Deposit, Withdraw**|**-**|
|**Suspended**|**View only**|**Withdraw, Transfer**|
|**Closed**|**View only**|**Deposit, Withdraw**|



**Test transitions and expected behavior:** 

- **Deposit in Closed → fail** 

- **Appeal from Suspended → Validates transition back to Verified** 

# **Integration Testing** 

**Simulate user flow from GUI → Controller → Account methods:** 

- **Deposit clicked → controller validates → calls Account.deposit()** 

- **Mock services where needed** 

- **Test response messages on GUI (e.g., “Deposit successful”)** 

# **Student Deliverables** 

## **Section A: Black-Box Testing** 

- Identify boundary cases for deposits, withdrawals 

- Validate behavior against requirements (e.g., transfer limit) 

- Create **Equivalence Partitioning** and **Boundary Value Analysis** tables 

- **Section B: White-Box Testing** 

- Analyze TransactionProcessor code for: 

   - Decision paths 

   - Loops and branches 

- Create **Control Flow Graphs** 

- Write **unit-level test cases** with coverage annotations 

- **Section C: UI Testing** 

- Analyze GUI files for: 

   - Input validation 

   - UX errors 

- Create functional tests using tools like Selenium or manual checklists 

## **Section D: State-Based Testing** 

- Generate test scenarios from the state diagram 

- Example: What happens if a suspended account tries a transaction? 

- Design a **state transition matrix** with expected results 

## **Section E: Test-Driven Development (TDD) for New Feature** 

- Simulate adding a new feature: "Client Credit Score Check" 

- Write test cases before implementation 

- Include: 

   - Test Plan 

   - Expected behavior 

   - Stub code + full implementation 

## **Reporting and Documentation** 

Each student (or team) must submit: 

## **Testing Artifacts Overview** 

|**Artifact**|**Format**|**Description**|
|---|---|---|
|**Test Case**<br>**Documents**|Structured Tables|Includes test inputs and expected outputs|
|**Code Coverage**<br>**Report**|PDF or Text Export|Shows percentage of code covered by tests|
|**UI Bug List**|Bullet Format|Contains screenshots and notes on UI issues|
|**TDD Summary**|Narrative Report|Explains thought process and key learning<br>points|
|**Final Presentation**|Slides or<br>Infographic|Summarizes all testing types and findings|



## **Evaluation Criteria** 

|**Component**|**Weight**|
|---|---|
|Black & White Box Tests|15%|
|Mutation Testing|10%|
|UI Testing|15%|
|State-Based Testing|20%|
|TDD Implementation|25%|
|Documentation & Creativity|15%|



# Major Task vs the course LOs 

||LO1|LO2|Lo3|Lo4|Lo5|
|---|---|---|---|---|---|
|Project|✓|✓|✓|✓|✓|



