# Line-by-Line Code Explanation: `BankingIntegrationTest.java`

**Source File:** `src/test/java/com/bank/integration/BankingIntegrationTest.java`  
**Role in the System:** Verifies the full banking integration chain (**GUI input → `ClientController` → `AccountService` → `AccountRepository` & `Account`**) using **15 automated tests**:
- **Group A (`IT01–IT06`):** Uses **JUnit 5 + Mockito** to prove how layers talk to each other (and that invalid inputs / failed transactions never call the service or write to the database).
- **Group B (`IT07–IT15`):** Uses **JUnit 5 with real objects only** (no mocks) to prove real balance updates, `$1,000.00` transfer limit enforcement, state restrictions, and full account lifecycle transitions end-to-end.

---

## Line-by-Line Breakdown

### Package, Imports & Outer Test Class (Lines 1–20)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **1** | `package com.bank.integration;` | Places our integration tests in the dedicated `com.bank.integration` test package. |
| **3–6** | `import com.bank.Account;` ... `ClientController;` | Imports the 4 production classes from `com.bank` that we are testing. |
| **7–14** | JUnit 5 & Mockito imports (`@BeforeEach`, `@DisplayName`, `@Nested`, `@Test`, `@ExtendWith`, `@InjectMocks`, `@Mock`, `MockitoExtension`) | Brings in JUnit 5's test annotations and Mockito's mocking annotations. |
| **16** | `import static org.junit.jupiter.api.Assertions.*;` | Lets us write `assertEquals(...)`, `assertTrue(...)`, `assertFalse(...)`, `assertNotEquals(...)` directly without typing `Assertions.` every time. |
| **17** | `import static org.mockito.Mockito.*;` | Lets us write `when(...)`, `verify(...)`, `verifyNoInteractions(...)`, `times(1)`, `never()` directly. |
| **19–20** | `@DisplayName(...) class BankingIntegrationTest {` | Outer test class that groups our two nested test suites cleanly in Maven/IDE test reports. |

---

### Group A: Mocked Collaboration Tests with Mockito (Lines 26–114)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **26–29** | `@Nested @ExtendWith(MockitoExtension.class) class MockedIntegrationTests` | `@Nested` groups related tests visually. `@ExtendWith(MockitoExtension.class)` tells JUnit 5 to automatically initialize all `@Mock` and `@InjectMocks` fields before each test. |
| **31–32** | `@Mock private AccountService mockAccountService;` | Creates a fake, controllable `AccountService` ("stunt double") that records every method call made to it. |
| **34–35** | `@InjectMocks private ClientController controller;` | Creates a **real** `ClientController` and automatically passes `mockAccountService` into its constructor (`new ClientController(mockAccountService)`). |
| **37–38** | `@Mock private AccountRepository mockRepository;` | Creates a fake database repository used in `IT06` to verify whether `save(...)` is called. |
| **40–49** | **IT01:** `it01_validDepositInputDelegatesToServiceAndReturnsSuccessMessage` | **Arrange (line 43):** Tell the mock service *"if someone calls `processDeposit("ACC-1001", 250.0)`, return `true`."*<br>**Act (line 45):** Call `controller.handleDepositInput("ACC-1001", "250.00")`.<br>**Assert (lines 47–48):** Confirm `"Deposit successful"` came back (JUnit) AND confirm `processDeposit` was called exactly once with `250.0` (Mockito). |
| **51–58** | **IT02:** `it02_nonNumericDepositInputRejectedBeforeCallingService` | Passes `"abc"` to `handleDepositInput`. Checks that `"Error: Invalid numeric amount"` is returned AND `verifyNoInteractions(mockAccountService)` proves the controller stopped early and never called the service. |
| **60–67** | **IT03:** `it03_blankWithdrawalInputRejectedBeforeCallingService` | Passes whitespace `"   "` to `handleWithdrawalInput`. Asserts `"Error: Amount is required"` and `verifyNoInteractions(mockAccountService)`. |
| **69–76** | **IT04:** `it04_negativeWithdrawalInputRejectedBeforeCallingService` | Passes `"-50"` to `handleWithdrawalInput`. Asserts `"Error: Amount must be greater than zero"` and `verifyNoInteractions(mockAccountService)` — proving negative amounts are stopped at the controller gate. |
| **78–90** | **IT05:** `it05_mockedServiceWithdrawalFailureReturnsErrorMessage` | Programs `mockAccountService.processWithdrawal(...)` to return `false` (simulating overdraft/suspended/closed). Verifies controller returns the exact official failure string and called `processWithdrawal` once. |
| **92–113** | **IT06:** `it06_repositorySaveCalledOnSuccessAndNeverOnFailure` | Plugs `mockRepository` into a **real** `AccountService`:<br>- **Lines 103–106 (Success case):** Depositing `$200` into a `Verified` account updates its balance to `$1200` AND calls `mockRepository.save("ACC-1001", verifiedAccount)` once.<br>- **Lines 109–112 (Failure case):** Depositing `$200` into a `Closed` account returns `false`, leaves balance at `$500`, AND `verify(mockRepository, never()).save(...)` proves the database was **never** written to on failure! |

---

### Group B: Real End-to-End Integration Tests (Lines 120–266)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **120–125** | `@Nested class EndToEndIntegrationTests` + fields | Groups all real multi-layer tests (zero mocks—real `ClientController`, real `AccountService`, real in-memory repository, and real `Account` objects). |
| **127–137** | `@BeforeEach void setUp()` | Runs automatically **before every single test** (`IT07`–`IT15`) to give each test a brand-new, isolated set of 5 accounts (`ACC-1001` `$1000` Verified, `ACC-1002` `$500` Verified, `ACC-2001` `$1000` Suspended, `ACC-3001` `$1000` Closed, `ACC-4001` `$1500` Verified). That way one test's balance change can never pollute another test! |
| **139–146** | **IT07:** Valid deposit end-to-end | Deposits `"200.00"` into `ACC-1001`; checks `"Deposit successful"` and balance == `1200.0` (the `0.001` third argument is a tiny floating-point tolerance standard for `double` comparisons). |
| **148–155** | **IT08:** Valid withdrawal end-to-end | Withdraws `"50"` from `ACC-1001`; checks `"Withdrawal successful"` and balance == `950.0`. |
| **157–167** | **IT09:** Overdraft withdrawal blocked | Tries to withdraw `1500.0` from `ACC-1001` (balance `1000.0`); verifies exact failure message and balance remains `1000.0`. |
| **169–179** | **IT10:** `Suspended` account blocks withdrawal | Tries to withdraw `50.0` from `ACC-2001` (`Suspended`); verifies failure message and balance remains `1000.0`. |
| **181–193** | **IT11:** `Closed` account blocks deposit & withdrawal | Attempts both deposit (`100.0`) and withdrawal (`50.0`) on `ACC-3001` (`Closed`); verifies exact failure messages and unchanged balance `1000.0`. |
| **195–203** | **IT12:** Valid transfer updates both accounts | Transfers `"300"` from `ACC-1001` (`$1000`) to `ACC-1002` (`$500`); verifies `"Transfer successful"`, `ACC-1001 == 700.0`, and `ACC-1002 == 800.0`. |
| **205–213** | **IT13:** Transfer to `Closed` account blocked safely | Attempts transfer of `300.0` from `ACC-1001` to `Closed` account `ACC-3001`; verifies exact transfer failure message and proves **no money was deducted** from `ACC-1001` (`1000.0` and `1000.0`). |
| **215–229** | **IT14:** Strict `$1,000.00` daily transfer limit boundary | Uses `ACC-4001` (`$1500` balance, so balance is NOT the bottleneck):<br>- **Lines 219–222:** Transferring `$1000.01` fails with `"Transfer failed: Check status, balance, or transfer limit ($1000.0)"` and leaves both balances unchanged.<br>- **Lines 225–228:** Transferring exactly `$1000.00` succeeds (`ACC-4001` becomes `500.0`, `ACC-1002` becomes `1500.0`). |
| **231–264** | **IT15:** Full account lifecycle integration | Registers a fresh `Unverified` account (`ACC-5001`, `$1000`) and walks it through its complete real-world lifecycle:<br>1. `Verify` → `Verified` (withdrawal succeeds, balance `900.0`)<br>2. `Violation` → `Suspended` (withdrawal blocked, balance stays `900.0`)<br>3. `Appeal` → `Verified` again (withdrawal succeeds, balance `800.0`)<br>4. `AdminAction` → `Closed` (deposit & withdrawal blocked; illegal `Appeal` from `Closed` is ignored so status stays `Closed` and balance stays `800.0`). |

---

## Note on Java 23 Compatibility Fix in `pom.xml`
Because your computer runs **Java 23** while the project's `pom.xml` specifies **Mockito 5.11.0**, we added one `<argLine>` setting to `maven-surefire-plugin` in `pom.xml`:
```xml
<argLine>@{argLine} -Dnet.bytebuddy.experimental=true -XX:+EnableDynamicAgentLoading</argLine>
```
- `@{argLine}` keeps **JaCoCo** code coverage working at the same time.
- `-Dnet.bytebuddy.experimental=true` lets Mockito 5.11.0's ByteBuddy engine support Java 23 smoothly without needing to download newer JARs or break offline builds.
- `-XX:+EnableDynamicAgentLoading` suppresses Java 23's dynamic agent warning cleanly.
