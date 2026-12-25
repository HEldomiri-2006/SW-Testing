# Line-by-Line Code Explanation: `ClientController.java`

**Source File:** `src/main/java/com/bank/ClientController.java`  
**Role in the System:** The **Controller layer** ("front-desk teller") matching the exact method signatures, `$1,000.00` daily transfer limit, and exact GUI response strings from `BankingSystemCodePackage.java` and `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`, **plus** raw-string GUI validation helpers (`handleDepositInput`, `handleWithdrawalInput`, `handleTransferInput`) for testing text box inputs like `""`, `"abc"`, and `"-50"`.

---

## Line-by-Line Breakdown

### Fields & Constructor (Lines 1–13)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **1–6** | `private final AccountService accountService;`<br>`private final double dailyTransferLimit = 1000.0;` | Holds the `AccountService` dependency and defines the official **`$1,000.00` daily/per-transaction transfer limit** from Guidelines Section 4. |
| **8–13** | `public ClientController(AccountService accountService)` | **Constructor Injection:** Accepts either a real `AccountService` (for end-to-end tests) or a Mockito `@Mock AccountService` (for isolated tests). Rejects `null`. |

### Deposit Handlers (Lines 15–35)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **16–22** | `public String handleDeposit(String accountNumber, double amount)` | **Official method:** Calls `accountService.processDeposit(...)` and returns `"Deposit successful"` on `true` or `"Deposit failed: Invalid amount or account closed"` on `false`. |
| **25–35** | `public String handleDepositInput(String accountNumber, String rawAmount)` | **GUI raw-string handler:** Checks for blank account number and runs `validateRawAmount(rawAmount)` **before** calling `accountService` (preventing empty/`"abc"`/negative inputs from ever reaching the service layer!). If valid, parses the `double` and delegates to `handleDeposit`. |

### Withdrawal Handlers (Lines 37–57)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **38–44** | `public String handleWithdrawal(String accountNumber, double amount)` | **Official method:** Calls `accountService.processWithdrawal(...)` and returns `"Withdrawal successful"` or `"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"`. |
| **47–57** | `public String handleWithdrawalInput(String accountNumber, String rawAmount)` | **GUI raw-string handler:** Validates raw text input first (blocking `""`, `"abc"`, `"0"`, `"-50"` at the controller), then delegates to `handleWithdrawal`. |

### Transfer Handlers & `$1,000.00` Limit (Lines 59–92)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **60–73** | `public String handleTransfer(String sourceAccNo, String targetAccNo, double amount)` | **Official method:** Checks both accounts exist (returning `"Transfer failed: Account not found"` if either is missing), then calls `accountService.processTransfer(..., dailyTransferLimit)`. Returns `"Transfer successful"` or the exact required error string `"Transfer failed: Check status, balance, or transfer limit ($1000.0)"`. |
| **76–92** | `public String handleTransferInput(String sourceAccNo, String targetAccNo, String rawAmount)` | **GUI raw-string handler:** Validates source/recipient are non-blank and not identical, validates `rawAmount`, then delegates to `handleTransfer`. |

### Accessors & Shared Input Validator (Lines 94–129)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **94–112** | `getAccountStatus`, `getAccountBalance`, `getDailyTransferLimit` | Convenience read helpers returning `"Unknown"` / `-1.0` for missing accounts and `1000.0` for the daily transfer limit. |
| **114–128** | `private String validateRawAmount(String rawAmount)` | Shared text validator: returns `"Error: Amount is required"` for null/blank, `"Error: Invalid numeric amount"` when `Double.parseDouble` throws `NumberFormatException` (e.g., `"abc"`), `"Error: Amount must be greater than zero"` for `<= 0` / `NaN` / `Infinity`, or `null` when valid. |
