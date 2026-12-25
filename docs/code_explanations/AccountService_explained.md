# Line-by-Line Code Explanation: `AccountService.java`

**Source File:** `src/main/java/com/bank/AccountService.java`  
**Role in the System:** The **Service layer** ("back-office manager") integrating the official method signatures from `BankingSystemCodePackage.java` (`addAccount`, `findAccount`, `processDeposit`, `processWithdrawal`) alongside `AccountRepository` support so Mockito can verify database reads/writes.

---

## Line-by-Line Breakdown

### Package, Imports & Constructors (Lines 1–34)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **1–8** | Package, `HashMap`/`Map` imports, `private final AccountRepository repository;` | Declares `AccountService` inside `com.bank` and holds a reference to its storage layer (`AccountRepository`). |
| **10–15** | `public AccountService(AccountRepository repository)` | **Dependency Injection constructor:** Allows tests to pass a Mockito `@Mock AccountRepository` so we can verify database calls. Rejects `null`. |
| **17–19** | `public AccountService()` | **Default constructor:** Automatically creates an in-memory `HashMap` repository for real end-to-end tests. |
| **21–34** | `createInMemoryRepository()` | Builds an anonymous `AccountRepository` backed by a `HashMap<String, Account>` (`findByAccountNumber` calls `storage.get`, `save` calls `storage.put`). |

### Account Registration & Lookup (Lines 36–58)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **36–41** | `public void addAccount(Account account)` | **Official method from `BankingSystemCodePackage.java`:** Registers an `Account` using its built-in `account.getAccountNumber()` (e.g., `"ACC-1001"`). |
| **43–51** | `public void registerAccount(String accountNumber, Account account)` | Validates that `accountNumber` is non-blank and `account` is non-null, then saves it to `repository`. |
| **53–58** | `public Account findAccount(String accountNumber)` | **Official method:** Returns `null` if input is blank; otherwise looks up the account in `repository`. |

### Transaction Processing (Lines 60–110)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **60–70** | `public boolean processDeposit(String accountNumber, double amount)` | **Official method:** Finds the account, calls `account.deposit(amount)`, and calls `repository.save(...)` **only if the deposit succeeded** (so failed deposits never write to the database). |
| **72–85** | `public boolean processWithdrawal(String accountNumber, double amount)` | **Official method:** Rejects `amount <= 0` or missing accounts, calls `account.withdraw(amount)`, and saves to `repository` **only on success**. |
| **87–109** | `public boolean processTransfer(String sourceAccNo, String targetAccNo, double amount, double transferLimit)` | Validates both account numbers are non-blank and distinct, fetches both `Account` objects, calls `source.transfer(target, amount, transferLimit)` (which enforces the `$1,000.00` limit, balance, and status rules), and saves **both** updated accounts to `repository` only when the transfer succeeds. |
