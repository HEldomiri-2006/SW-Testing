# Line-by-Line Code Explanation: `AccountRepository.java`

**Source File:** `src/main/java/com/bank/AccountRepository.java`  
**Role in the System:** Represents the **Database / Storage layer** ("the bank's filing cabinet") mentioned in `term_project_Fall_2026.md` (*"controller calls service, database updates"*).

---

## Why Is This an `interface` Instead of a `class`?
In Java, an **interface** is a contract that lists *what* operations exist without tying you to *how* data is stored.
- In a real production bank, a class implementing `AccountRepository` would talk to a SQL database.
- In our end-to-end tests, `AccountService` uses an in-memory `HashMap` implementation of `AccountRepository`.
- In our **Mockito integration tests**, Mockito creates a fake (`@Mock`) `AccountRepository` so we can verify whether `save(...)` was called—without needing any real database!

---

## Line-by-Line Breakdown

| Line(s) | Code | Plain-English Explanation |
| :--- | :--- | :--- |
| **1** | `package com.bank;` | Declares that this file belongs to the `com.bank` package (the same folder/namespace as `Account`, `AccountService`, and `ClientController`, so they can use each other without extra imports). |
| **3** | `public interface AccountRepository {` | Starts the public interface definition named `AccountRepository`. `public` means classes in other packages (including our test package `com.bank.integration`) can see and mock it. |
| **5** | `Account findByAccountNumber(String accountNumber);` | Contract method #1: Given an account number (like `"123456789"`), look up and return the matching `Account` object—or `null` if no account with that number exists. |
| **7** | `void save(String accountNumber, Account account);` | Contract method #2: Store or update the given `Account` object under its `accountNumber` in storage (`void` means it returns nothing). |
| **8** | `}` | Closes the `AccountRepository` interface definition. |
