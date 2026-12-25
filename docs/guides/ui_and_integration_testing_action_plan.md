# Member 5 Action Plan: UI Testing (Section C) & Integration Testing

**Your Role:** UI Testing (Section C) + Integration Testing  
**Weight:** 15% (UI Testing) + contributes to Documentation & Creativity (15%)  
**Drawing Required:** None (code, structured checklists, and screenshots only)

---

## 1. Can You Start Alone Right Now, or Do You Need to Wait?

**Short answer: You can start immediately and finish 90% of your work completely alone.**

You do **not** need to wait for your teammates to finish Black-Box, White-Box, Mutation, or TDD before writing your tests. Your work depends only on the **provided project artifacts** (the HTML/GUI files and the `Account`, `ClientController`, and `AccountService` classes).

### What You Need from Teammates (Minimal Dependencies)
| Teammate | What You Need from Them | When You Need It |
| :--- | :--- | :--- |
| **Member 1 (Repo Setup)** | Confirm everyone is pushing to the same GitHub repo and `pom.xml` (if you already generated the repo with Antigravity, share it with them). | Day 1 |
| **Member 4 (State-Based)** | Quick sync on the exact allowed/blocked actions per state so your UI button-enabling checks match their State Transition Matrix 100%. | Before finalizing tests |
| **Member 6 (Presentation Lead)** | Send them 1–2 slides summarizing your UI tests, UI Bug List screenshots, and Integration test results. | Final submission week |

---

## 2. Exact Project Requirements (Nothing Missed)

Before writing any code, here is every single requirement from the project PDF that falls under your responsibility:

### From Section C: UI Testing
1. **Analyze GUI files / screens** (`login.html`, `dashboard.html`, transaction pages) for:
   * **Input validation** (negative amounts, zero, empty fields, non-numeric text like `"abc"`).
   * **UX errors** (typos, misaligned elements, unclear or stuck notification messages, missing labels).
2. **Functional checks** for:
   * **Proper rendering of the Status Label** (`Verified`, `Suspended`, `Closed`).
   * **Buttons disabled based on account state** (e.g., `Transfer` and `Withdraw` disabled when `Suspended`; `Deposit`, `Withdraw`, `Transfer` disabled when `Closed`).
   * **Input validation errors displayed** in the Notification Box.
3. **Execution:** Create functional tests using **Selenium WebDriver** (e.g., `assertTrue(button.isEnabled())`) and/or **manual checklists**.
4. **Required Deliverable:** **UI Bug List** in **bullet format**, containing **screenshots** and notes on every UI/UX issue found.

### From Integration Testing
1. **Simulate the full user flow:** GUI $\rightarrow$ `ClientController` $\rightarrow$ `AccountService` / `Account` methods.
2. **Verify the chain of calls:** e.g., Deposit clicked $\rightarrow$ `ClientController` validates input $\rightarrow$ calls `Account.deposit()` $\rightarrow$ balance updates.
3. **Use Mocks where needed:** Use **Mockito** to mock external dependencies (such as a database, `AccountService`, or notification service).
4. **Test response messages on GUI:** Verify that the controller/service returns the exact expected message to display in the Notification Box (e.g., `"Deposit successful"` or an appropriate failure message).

---

## 3. Step-by-Step To-Do List

### Phase 1: Inspect the Provided Artifacts (Day 1)
- [ ] **Step 1.1:** Place the provided HTML/GUI files (`login.html`, `dashboard.html`, transaction pages) into `src/main/resources/gui/`.
- [ ] **Step 1.2:** Place the provided Java classes (`Account.java`, `ClientController.java`, `AccountService.java`) into `src/main/java/com/bank/`.
- [ ] **Step 1.3:** Open `dashboard.html` (and `login.html`) in Chrome/Edge and open **DevTools (`F12`)** to inspect the `id` or `name` attributes of every UI element:
  * Text fields: `Client Name`, `Account Number`, `Balance`, amount input box
  * Buttons: `Deposit`, `Withdraw`, `Transfer`, `View Statement`
  * Status Label (`Verified`, `Suspended`, `Closed`)
  * Notification Box (success/failure messages)

---

### Phase 2: UI Testing & Bug Hunting (Section C)
- [ ] **Step 2.1: Run Manual UI & UX Checks**
  Test every screen in the browser and record any bugs or UX flaws you notice. Specifically check:
  * Does the Status Label accurately show `Verified`, `Suspended`, or `Closed`?
  * When `Suspended`: are `Withdraw` and `Transfer` buttons disabled?
  * When `Closed`: are `Deposit`, `Withdraw`, and `Transfer` buttons disabled while `View Statement` remains viewable?
  * When you type `-100`, `0`, empty string `""`, or `"abc"` into the amount field, does a clear error message appear in the Notification Box?
  * **UX checks:** Look for typos (e.g., extra periods like `"View Statement."`), overlapping buttons, or stale messages (e.g., `"Deposit successful"` remaining on screen after a failed withdrawal).
- [ ] **Step 2.2: Capture Screenshots for the UI Bug List**
  * Take a clear screenshot of **every** UI/UX issue you find.
  * Save them in `docs/ui_screenshots/` (e.g., `bug1_suspended_transfer_enabled.png`).
- [ ] **Step 2.3: Write `docs/4_UI_Bug_List.md`**
  * Use **bullet format** (explicitly required by the project PDF).
  * For each bug, include:
    * **Bug Title & Location** (e.g., Dashboard — Transfer Button)
    * **What Happened vs. Expected Behavior**
    * **Embedded Screenshot**
    * **Short UX/Functional Note**
- [ ] **Step 2.4: Write Automated Selenium Tests (`DashboardUITest.java`)**
  * File: `src/test/java/com/bank/ui/DashboardUITest.java`
  * Write JUnit 5 + Selenium tests that load your local HTML file (e.g., `driver.get("file:///.../dashboard.html")`) and assert:
    1. Status label renders properly (`assertEquals("Verified", statusLabel.getText())`).
    2. State-dependent button visibility/enabling (`assertTrue(depositBtn.isEnabled())` when `Verified`; `assertFalse(transferBtn.isEnabled())` when `Suspended`; `assertFalse(depositBtn.isEnabled())` when `Closed`).
    3. Valid deposit updates the Notification Box to `"Deposit successful"`.
    4. Invalid input (negative or empty) displays an input validation error in the Notification Box.
  * Run `mvn test -Dtest=DashboardUITest` and verify all tests execute cleanly.

---

### Phase 3: Integration Testing (Mockito + JUnit 5)
- [ ] **Step 3.1: Map the Module Connections**
  Review how `ClientController`, `AccountService`, and `Account` call each other:
  $$\text{GUI Action} \rightarrow \text{ClientController} \rightarrow \text{AccountService} \rightarrow \text{Account}$$
- [ ] **Step 3.2: Write `BankingIntegrationTest.java`**
  * File: `src/test/java/com/bank/integration/BankingIntegrationTest.java`
  * Use `@ExtendWith(MockitoExtension.class)` with `@Mock` and `@InjectMocks` where external services/databases need mocking, and real `Account` objects to verify actual balance updates.
  * Implement these core end-to-end integration test cases:
    1. **Valid Deposit Flow:** Simulate Deposit clicked $\rightarrow$ `ClientController` validates input $\rightarrow$ calls `Account.deposit(500)` $\rightarrow$ verifies balance increases by `500` $\rightarrow$ verifies GUI response message is `"Deposit successful"`.
    2. **Invalid Deposit Flow (Negative/Zero):** Simulate Deposit clicked with `-100` $\rightarrow$ `ClientController` rejects or `Account.deposit()` returns `false` $\rightarrow$ balance unchanged $\rightarrow$ verifies failure response message.
    3. **Valid Withdrawal Flow:** Simulate Withdraw clicked on `Verified` account $\rightarrow$ calls `Account.withdraw(200)` $\rightarrow$ verifies balance decreases by `200` $\rightarrow$ verifies success message.
    4. **Blocked Withdrawal Flow (`Suspended` Account):** Simulate Withdraw clicked on `Suspended` account $\rightarrow$ `Account.withdraw()` returns `false` $\rightarrow$ balance unchanged $\rightarrow$ verifies error message returned to GUI.
    5. **Blocked Deposit/Withdrawal Flow (`Closed` Account):** Simulate Deposit/Withdraw on `Closed` account $\rightarrow$ returns `false` $\rightarrow$ balance unchanged $\rightarrow$ verifies error message.
    6. **Overdraft Withdrawal Flow:** Simulate Withdraw greater than balance $\rightarrow$ returns `false` $\rightarrow$ balance unchanged $\rightarrow$ verifies insufficient funds message.
    7. **Mock Verification:** Use Mockito's `verify(...)` to prove that `ClientController` actually invoked the service/account methods (or did *not* invoke the database update when validation failed).
- [ ] **Step 3.3: Run and Verify**
  * Run `mvn test -Dtest=BankingIntegrationTest` and confirm 100% of integration tests pass.

---

### Phase 4: Final Wrap-Up & Handoff
- [ ] **Step 4.1:** Run the full test suite (`mvn test`) to make sure your tests don't break anyone else's code.
- [ ] **Step 4.2:** Push your final code and `docs/4_UI_Bug_List.md` (+ screenshots) to GitHub.
- [ ] **Step 4.3:** Send Member 6 (Presentation Lead) a 1–2 slide summary covering:
  * Number of UI & Integration tests written and pass rate
  * Top 2–3 UI/UX bugs found (with screenshots)
  * Diagram/summary of the mocked integration flow (GUI $\rightarrow$ Controller $\rightarrow$ Account)