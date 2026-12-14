# Control Flow Graphs — `Account.deposit()` and `Account.withdraw()`

Source file: [Account.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/Account.java)  
White-box test suite: [AccountWhiteBoxTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/AccountWhiteBoxTest.java)

Visual exports in this folder:
- `CFG_Account_deposit.svg` / `CFG_Account_deposit.drawio`
- `CFG_Account_withdraw.svg` / `CFG_Account_withdraw.drawio`

---

## 1. `Account.deposit(double amount)` (Lines 13–19)

### Control Flow Graph

```mermaid
flowchart TD
    N1(["N1: Start deposit(amount)"]) --> N2{"N2: status.equals(&quot;Closed&quot;)?"}
    N2 -- True --> N4["N4: return false;"]
    N2 -- False --> N3{"N3: amount <= 0?"}
    N3 -- True --> N4
    N3 -- False --> N5["N5: balance += amount;"]
    N5 --> N6["N6: return true;"]
    N4 --> N7(["N7: End"])
    N6 --> N7
```

### Node-to-Line Mapping

| Node | Type | Code / Statement | Source Line |
| :--- | :--- | :--- | :--- |
| `N1` | Start | `public boolean deposit(double amount)` | `Account.java:13` |
| `N2` | Decision | `status.equals("Closed")` | `Account.java:14` |
| `N3` | Decision | `amount <= 0` | `Account.java:14` |
| `N4` | Statement | `return false;` | `Account.java:15` |
| `N5` | Statement | `balance += amount;` | `Account.java:17` |
| `N6` | Statement | `return true;` | `Account.java:18` |
| `N7` | End | Method exit | `Account.java:19` |

### Cyclomatic Complexity

- Nodes ($N$) = **7**
- Edges ($E$) = **8**
- Predicate nodes ($P$) = **2** (`N2`, `N3`)
- $V(G) = E - N + 2 = 8 - 7 + 2 = \mathbf{3}$ (equivalently $P + 1 = 2 + 1 = \mathbf{3}$)

### Basis Paths & Test Traceability

| Path ID | Independent Path | Covering JUnit Test(s) |
| :--- | :--- | :--- |
| **P1** | `N1 -> N2 (True) -> N4 -> N7` | `testDeposit_ClosedAccount_ReturnsFalse` |
| **P2** | `N1 -> N2 (False) -> N3 (True) -> N4 -> N7` | `testDeposit_NegativeAmount_ReturnsFalse`, `testDeposit_ZeroAmount_ReturnsFalse` |
| **P3** | `N1 -> N2 (False) -> N3 (False) -> N5 -> N6 -> N7` | `testDeposit_VerifiedPositiveAmount_ReturnsTrue`, `testDeposit_SuspendedPositiveAmount_ReturnsTrue` |

---

## 2. `Account.withdraw(double amount)` (Lines 21–27)

### Control Flow Graph

```mermaid
flowchart TD
    N1(["N1: Start withdraw(amount)"]) --> N2{"N2: status.equals(&quot;Closed&quot;)?"}
    N2 -- True --> N5["N5: return false;"]
    N2 -- False --> N3{"N3: status.equals(&quot;Suspended&quot;)?"}
    N3 -- True --> N5
    N3 -- False --> N4{"N4: amount > balance?"}
    N4 -- True --> N5
    N4 -- False --> N6["N6: balance -= amount;"]
    N6 --> N7["N7: return true;"]
    N5 --> N8(["N8: End"])
    N7 --> N8
```

### Node-to-Line Mapping

| Node | Type | Code / Statement | Source Line |
| :--- | :--- | :--- | :--- |
| `N1` | Start | `public boolean withdraw(double amount)` | `Account.java:21` |
| `N2` | Decision | `status.equals("Closed")` | `Account.java:22` |
| `N3` | Decision | `status.equals("Suspended")` | `Account.java:22` |
| `N4` | Decision | `amount > balance` | `Account.java:22` |
| `N5` | Statement | `return false;` | `Account.java:23` |
| `N6` | Statement | `balance -= amount;` | `Account.java:25` |
| `N7` | Statement | `return true;` | `Account.java:26` |
| `N8` | End | Method exit | `Account.java:27` |

### Cyclomatic Complexity

- Nodes ($N$) = **8**
- Edges ($E$) = **10**
- Predicate nodes ($P$) = **3** (`N2`, `N3`, `N4`)
- $V(G) = E - N + 2 = 10 - 8 + 2 = \mathbf{4}$ (equivalently $P + 1 = 3 + 1 = \mathbf{4}$)

### Basis Paths & Test Traceability

| Path ID | Independent Path | Covering JUnit Test(s) |
| :--- | :--- | :--- |
| **P1** | `N1 -> N2 (True) -> N5 -> N8` | `testWithdraw_ClosedAccount_ReturnsFalse` |
| **P2** | `N1 -> N2 (False) -> N3 (True) -> N5 -> N8` | `testWithdraw_SuspendedAccount_ReturnsFalse` |
| **P3** | `N1 -> N2 (False) -> N3 (False) -> N4 (True) -> N5 -> N8` | `testWithdraw_OverdraftAmount_ReturnsFalse` |
| **P4** | `N1 -> N2 (False) -> N3 (False) -> N4 (False) -> N6 -> N7 -> N8` | `testWithdraw_VerifiedValidAmount_ReturnsTrue`, `testWithdraw_ExactBalanceBoundary_ReturnsTrue` |
