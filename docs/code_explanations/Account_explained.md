# Line-by-Line Code Explanation: `Account.java`

**Source File:** `src/main/java/com/bank/Account.java`  
**Role in the System:** Core bank account ledger object integrating the official `BankingSystemCodePackage.java` specification and the State Transition Matrix from `Software_Testing_Term_Project_Guidelines_Fall_2026 (1).docx`, while remaining 100% backward-compatible with the original 2-argument constructor.

---

## Line-by-Line Breakdown

### Fields & Constructors (Lines 1–18)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **1** | `package com.bank;` | Places `Account` in the team's shared `com.bank` package. |
| **5–7** | `private String accountNumber;`<br>`private double balance;`<br>`private String status;` | Stores the account's unique ID (e.g., `"ACC-1001"`), current balance, and lifecycle state (`"Unverified"`, `"Verified"`, `"Suspended"`, or `"Closed"`). |
| **9–13** | `public Account(String accountNumber, double initialBalance, String initialStatus)` | **Official Constructor** from `BankingSystemCodePackage.java` — initializes the account with its ID, opening balance, and initial state. |
| **16–18** | `public Account(double initialBalance, String initialStatus)` | **Backward-compatible constructor** — delegates to the 3-argument constructor using `"ACC-0000"` as default ID so any teammate tests written against the original 2-argument constructor keep compiling cleanly. |

### `deposit` & `withdraw` (Lines 20–37)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **20–26** | `public boolean deposit(double amount)` | Rejects deposits if the account is `"Closed"` or `amount <= 0`; otherwise adds `amount` to `balance` and returns `true`. |
| **28–37** | `public boolean withdraw(double amount)` | Rejects withdrawals if the account is `"Closed"` or `"Suspended"`, if `amount <= 0` (fixing the negative-withdrawal bug from the first snippet!), or if `amount > balance` (overdraft prevention). Otherwise subtracts `amount` and returns `true`. |

### `transfer` (Lines 39–53)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **39** | `public boolean transfer(Account targetAccount, double amount, double transferLimit)` | Official transfer method from `BankingSystemCodePackage.java`, enforcing the strict **`$1,000.00` daily transfer limit** rule. |
| **40–42** | `if (status.equals("Closed") \|\| status.equals("Suspended")) return false;` | Blocks transfers when the source account is `Closed` or `Suspended`. |
| **43–45** | `if (amount <= 0 \|\| amount > transferLimit \|\| amount > balance) return false;` | Blocks invalid amounts (`<= 0`), transfers exceeding the `$1,000.00` transfer limit, and overdrafts (`> balance`). |
| **46–48** | `if (targetAccount == null \|\| targetAccount == this \|\| targetAccount.getStatus().equals("Closed")) return false;` | Blocks transfers to a missing account, to the exact same account, or to a `Closed` destination account (so money is never deducted when the target cannot receive it!). |
| **50–52** | `this.balance -= amount; targetAccount.deposit(amount); return true;` | Safely subtracts from this account and deposits into `targetAccount`, returning `true`. |

### `updateStatus` State Machine (Lines 55–89)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **55–58** | `public void updateStatus(String trigger)` | Applies official state transitions from the State Transition Matrix (Guidelines Page 2). Ignores `null` triggers safely. |
| **60–65** | `case "Verify": case "AdminVerify":` | Transitions `"Unverified"` → `"Verified"`. Ignored from any other state. |
| **66–70** | `case "Violation":` | Transitions `"Verified"` → `"Suspended"`. |
| **71–74** | `case "AdminAction": case "AdminClose":` | Permanently moves the account to terminal `"Closed"` state. |
| **75–79** | `case "AdminReject":` | Transitions `"Unverified"` → `"Closed"` (when onboarding KYC documents are rejected or time out). |
| **80–84** | `case "Appeal":` | Transitions `"Suspended"` → `"Verified"` ONLY when currently `"Suspended"` (blocks illegal attempts to reopen a `"Closed"` account!). |
| **85–88** | `default: break;` | Ignores any unknown trigger without changing the account state. |

### Getters & Setter (Lines 91–106)
| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **91–105** | `getBalance()`, `getStatus()`, `setStatus(String)`, `getAccountNumber()` | Standard accessor methods for inspecting balance, status, and account number (`ACC-XXXX`). |
