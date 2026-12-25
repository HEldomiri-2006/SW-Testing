# Merge Plan: `feature/ui-and-integration-testing` → `main`

**Repository:** `SW-Testing/` (`https://github.com/HEldomiri-2006/SW-Testing.git`)  
**Source Branch:** `feature/ui-and-integration-testing` (local working copy + `origin/feature/ui-and-integration-testing`)  
**Target Branch:** `main` (currently at `origin/main` commit `e15e713` — *"Add TX13-TX15 state transaction tests"*)  
**Status:** **PLAN ONLY — NO MERGE OR PUSH HAS BEEN EXECUTED YET.**

---

## 1. Important Findings Before Merging

After running `git fetch --all`, three critical things were discovered that would break `main` if we merged blindly:

1. **All teammates have already merged into `origin/main` (`e15e713`):**
   - Black-Box (`AccountBlackBoxTest.java`, `docs/1_BlackBox_Test_Cases.md`)
   - White-Box (`AccountWhiteBoxTest.java`, `TransactionProcessorTest.java`, `docs/2_Control_Flow_Graphs/*`, `docs/3_Code_Coverage_Report.pdf`)
   - Mutation Testing (`AccountMutationTestSuite.java`, `mutants/M1–M10/Account.java`, `docs/4_Mutation_Testing_Report.*`)
   - State-Based Testing (`AccountStateTest.java`, `AccountGuardConditionTest.java`, `TX13–TX15`)
   - TDD + Controller Integration (`CreditScoreService.java`, `CreditScoreServiceTest.java`, `ClientControllerCreditScoreTest.java`, `docs/5_TDD_Summary.md`)

2. **`origin/main` updated `Account.java` and `ClientController.java` (PR #9):**
   - **`Account.java`** now includes `private final int creditScore;` (default `600`) and `getCreditScore()`.
   - **`ClientController.java`** now:
     - Calls `CreditScoreService` inside `handleWithdrawal` and `handleTransfer`.
     - In `handleWithdrawal`, calls `accountService.findAccount(accountNumber)` + `account.withdraw(amount)` (instead of `accountService.processWithdrawal(...)`) and returns `"Withdrawal failed: Account not found"` if missing.
     - In `handleTransfer`, formats the failure string with a comma and two decimals: `"Transfer failed: Check status, balance, or transfer limit ($1,000.00)"` (instead of `($1000.0)`).
   - **Impact on `BankingIntegrationTest.java`:** `INT-04`, `INT-06`, `INT-09`, and the transfer failure assertions (`INT-12`, `INT-13`, `INT-14`, `INT-16`, `INT-17`, `INT-22`, `INT-23`) must be updated to match `origin/main`'s latest `ClientController.java`.

3. **Remote `origin/feature/ui-and-integration-testing` (`0e0d348`) has accidental clutter:**
   - Commit `0e0d348` accidentally zeroed out `README.md` (0 bytes) and added a broken `SW-Testing` submodule pointer. We must **NOT** let that overwrite `main`.

---

## 2. Exact File Policy (What Stays Untouched vs. What Gets Merged)

### A. Kept 100% Untouched from `origin/main`
- **All 5 production Java classes (`src/main/java/com/bank/`):**
  - `Account.java` *(kept from `origin/main`)*
  - `AccountService.java` *(kept from `origin/main`)*
  - `ClientController.java` *(kept from `origin/main`)*
  - `TransactionProcessor.java` *(kept from `origin/main`)*
  - `CreditScoreService.java` *(kept from `origin/main`)*
- **All teammates' tests, mutants, docs, and `README.md`:**
  - `README.md`
  - `src/test/java/com/bank/blackbox/`, `whitebox/`, `mutation/`, `state/`, `tdd/`
  - `mutants/M1`–`M10`
  - `docs/1_BlackBox_Test_Cases.md`, `docs/2_Control_Flow_Graphs/*`, `docs/2_WhiteBox_Test_Cases.md`, `docs/3_Code_Coverage_Report.pdf`, `docs/4_Mutation_Testing_Report.*`, `docs/5_TDD_Summary.md`

### B. Merged Into `main` (Member 5's UI & Integration Deliverables)
- **GUI Pages (`src/main/resources/gui/`):**
  - `login.html`
  - `dashboard.html`
  - `admin.html`
- **Automated Tests (`src/test/java/com/bank/`):**
  - `ui/DashboardUITest.java` (`UI01`–`UI12`)
  - `integration/BankingIntegrationTest.java` (`INT-01`–`INT-18`, `INT-21`–`INT-23`, updated for `origin/main`'s `ClientController.java`)
- **Build Config (`pom.xml`):**
  - Now **100% identical to `origin/main`** (the JDK 23 ByteBuddy Surefire `<argLine>` workaround was removed because `BankingIntegrationTest.java` now uses plain-Java manual written mocks).
- **Official Member 5 Documentation & Evidence (`docs/`):**
  - `docs/4_UI_Bug_List.md`
  - `docs/5_UI_Integration_Test_Cases.md`
  - `docs/member5_presentation_slides.md`
  - `docs/ui_screenshots/*.png` (all 6 screenshots)
  - `INTEGRATION_TEST_PLAN.md` & `FINAL_REVIEW_REPORT.md` *(can be placed at root or inside `docs/` — confirm below)*

### C. Excluded from `main` (Clutter / Accidental Files Kept Out)
- Broken `SW-Testing` submodule pointer from `0e0d348`
- Empty 0-byte `README.md` from `0e0d348`
- Large course copies (`term_project_Fall_2026.pdf`, `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`)
- Personal study notes (`docs/guides/`, `docs/code_explanations/`) *(unless you explicitly want them on `main`)*

---

## 3. Step-by-Step Merge Execution Plan (What I Will Do Once You Approve)

1. **Sync `feature/ui-and-integration-testing` safely with `origin/main`:**
   - Merge `origin/main` into `feature/ui-and-integration-testing` (or create a clean branch off `origin/main` and bring over Member 5's exact files cleanly so zero teammate files are deleted or overwritten).
   - Verify `git diff origin/main -- src/main/java/` returns **empty** (proving all 5 Java production classes on `main` are 100% untouched!).
2. **Update `BankingIntegrationTest.java` for `origin/main`'s latest `ClientController.java`:**
   - `INT-04`: Override `withdraw` in `MockAccount` (with `creditScore = 700`, `status = "Verified"`), stub it in `MockAccountService`, and verify `withdrawalCallCount` / `lastWithdrawalAmount`.
   - `INT-06`: Pass `creditScore = 700` to `MockAccount` (with `"Verified"` status) so `CreditScoreService` approves before `transfer(..., 1000.0)` is verified; expect `($1,000.00)`.
   - `INT-09`: Expect `"Withdrawal failed: Account not found"` for unregistered account `ACC-9999`.
   - `INT-12`, `INT-13`, `INT-14`, `INT-16`, `INT-17`, `INT-22`, `INT-23`: Expect `"Transfer failed: Check status, balance, or transfer limit ($1,000.00)"`.
3. **Run the FULL team Maven test suite (`mvn clean test`):**
   - Verify **all teammates' tests** (Black-Box, White-Box, Mutation, State-Based, TDD) + `DashboardUITest` (`12/12`) + `BankingIntegrationTest` compile and run cleanly together.
4. **Commit & Merge into `main`:**
   - Switch to `main`, fast-forward `main` to `origin/main` (`e15e713`), merge the clean `feature/ui-and-integration-testing` branch into `main`.
   - Verify `git diff origin/main -- src/main/java/` is **still 100% empty**.
5. **Push to GitHub:**
   - Push updated `feature/ui-and-integration-testing` and `main` to `origin`.

---

## 4. Two Decisions Needed From You Before I Proceed

1. **How should we handle the 5 bug-exposing tests (`INT-13`, `INT-17`, `INT-21`, `INT-22`, `INT-23`) on `main`?**
   - **Option A (Keep them failing):** Leave all 5 active — `mvn test` on `main` will report **5 failures** (proving the 5 bugs in original `Account.java`), though note Maven exits with `BUILD FAILURE` and skips the automatic JaCoCo report unless `-Dmaven.test.failure.ignore=true` is passed.
   - **Option B (Keep tests in code, mark with `@Disabled("Known bug in original Account.java — see FINAL_REVIEW_REPORT.md")`):** Preserves all 5 bug-catching tests verbatim in `BankingIntegrationTest.java` while keeping `mvn clean test` **100% GREEN (`BUILD SUCCESS`)** on `main` so teammates and JaCoCo are never blocked.

2. **Extra docs on `main`?**
   - Should `INTEGRATION_TEST_PLAN.md` and `FINAL_REVIEW_REPORT.md` be included on `main`? (And confirm you want `docs/guides/`, `docs/code_explanations/`, `.pdf`, and `.docx` excluded to keep `main` clean.)
