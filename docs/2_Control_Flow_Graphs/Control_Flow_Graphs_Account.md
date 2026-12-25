# Control Flow Graphs — `Account` (`deposit`, `withdraw`, `transfer`, `updateStatus`)

Source file: [Account.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/Account.java)  
White-box test suite: [AccountWhiteBoxTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/AccountWhiteBoxTest.java)

Visual exports in this folder:
- `CFG_Account_deposit.png` / `CFG_Account_deposit.svg` / `CFG_Account_deposit.drawio`
- `CFG_Account_withdraw.png` / `CFG_Account_withdraw.svg` / `CFG_Account_withdraw.drawio`
- `CFG_Account_transfer.png` / `CFG_Account_transfer.svg` / `CFG_Account_transfer.drawio`
- `CFG_Account_updateStatus.png` / `CFG_Account_updateStatus.svg` / `CFG_Account_updateStatus.drawio`

---

## 1. `Account.deposit(double amount)` (Lines 20–26)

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
| `N1` | Start | `public boolean deposit(double amount)` | `Account.java:20` |
| `N2` | Decision | `status.equals("Closed")` | `Account.java:21` |
| `N3` | Decision | `amount <= 0` | `Account.java:21` |
| `N4` | Statement | `return false;` | `Account.java:22` |
| `N5` | Statement | `balance += amount;` | `Account.java:24` |
| `N6` | Statement | `return true;` | `Account.java:25` |
| `N7` | End | Method exit | `Account.java:26` |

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
| **P3** | `N1 -> N2 (False) -> N3 (False) -> N5 -> N6 -> N7` | `testDeposit_VerifiedPositiveAmount_ReturnsTrue` (Pass); `testDeposit_SuspendedAccount_ReturnsFalse` (Fail — `TX13` / `OBS-01`), `testDeposit_UnverifiedAccount_ReturnsFalse` (Fail — `TX01` / `DEF-01`) |

> **State-diagram alignment note:** `Account.deposit` currently checks only `status.equals("Closed") || amount <= 0`, so both `"Suspended"` and `"Unverified"` accounts fall through into `P3` and mutate `balance`. The updated white-box tests `WB05` (`TX13`) and `WB42` (`TX01`) flag those missing status guards as failures.

---

## 2. `Account.withdraw(double amount)` (Lines 28–37)

### Control Flow Graph

```mermaid
flowchart TD
    N1(["N1: Start withdraw(amount)"]) --> N2{"N2: status.equals(&quot;Closed&quot;)?"}
    N2 -- True --> N6["N6: return false;"]
    N2 -- False --> N3{"N3: status.equals(&quot;Suspended&quot;)?"}
    N3 -- True --> N6
    N3 -- False --> N4{"N4: amount <= 0?"}
    N4 -- True --> N6
    N4 -- False --> N5{"N5: amount > balance?"}
    N5 -- True --> N6
    N5 -- False --> N7["N7: balance -= amount;"]
    N7 --> N8["N8: return true;"]
    N6 --> N9(["N9: End"])
    N8 --> N9
```

### Node-to-Line Mapping

| Node | Type | Code / Statement | Source Line |
| :--- | :--- | :--- | :--- |
| `N1` | Start | `public boolean withdraw(double amount)` | `Account.java:28` |
| `N2` | Decision | `status.equals("Closed")` | `Account.java:29` |
| `N3` | Decision | `status.equals("Suspended")` | `Account.java:29` |
| `N4` | Decision | `amount <= 0` | `Account.java:29` |
| `N5` | Decision | `amount > balance` | `Account.java:32` |
| `N6` | Statement | `return false;` | `Account.java:30, 33` |
| `N7` | Statement | `balance -= amount;` | `Account.java:35` |
| `N8` | Statement | `return true;` | `Account.java:36` |
| `N9` | End | Method exit | `Account.java:37` |

### Cyclomatic Complexity

- Nodes ($N$) = **9**
- Edges ($E$) = **12**
- Predicate nodes ($P$) = **4** (`N2`, `N3`, `N4`, `N5`)
- $V(G) = E - N + 2 = 12 - 9 + 2 = \mathbf{5}$ (equivalently $P + 1 = 4 + 1 = \mathbf{5}$)

### Basis Paths & Test Traceability

| Path ID | Independent Path | Covering JUnit Test(s) |
| :--- | :--- | :--- |
| **P1** | `N1 -> N2 (True) -> N6 -> N9` | `testWithdraw_ClosedAccount_ReturnsFalse` |
| **P2** | `N1 -> N2 (False) -> N3 (True) -> N6 -> N9` | `testWithdraw_SuspendedAccount_ReturnsFalse` |
| **P3** | `N1 -> N2 (False) -> N3 (False) -> N4 (True) -> N6 -> N9` | `testWithdraw_NegativeAmount_ReturnsFalse`, `testWithdraw_ZeroAmount_ReturnsFalse` |
| **P4** | `N1 -> N2 (False) -> N3 (False) -> N4 (False) -> N5 (True) -> N6 -> N9` | `testWithdraw_OverdraftAmount_ReturnsFalse` |
| **P5** | `N1 -> N2 (False) -> N3 (False) -> N4 (False) -> N5 (False) -> N7 -> N8 -> N9` | `testWithdraw_VerifiedValidAmount_ReturnsTrue`, `testWithdraw_ExactBalanceBoundary_ReturnsTrue`; `testWithdraw_UnverifiedAccount_ReturnsFalse` (Fail — `TX04` / `DEF-02`) |

> **State-diagram alignment note:** `Account.withdraw` has no `"Unverified"` predicate node, so an `"Unverified"` account with a valid amount falls through to `P5`. White-box test `WB43` (`TX04`) flags this missing guard as `DEF-02`.

---

## 3. `Account.transfer(Account targetAccount, double amount, double transferLimit)` (Lines 39–53)

### Control Flow Graph

```mermaid
flowchart TD
    N1(["N1: Start transfer(target, amount, limit)"]) --> N2{"N2: status.equals(&quot;Closed&quot;)?"}
    N2 -- True --> N9["N9: return false;"]
    N2 -- False --> N3{"N3: status.equals(&quot;Suspended&quot;)?"}
    N3 -- True --> N9
    N3 -- False --> N4{"N4: amount <= 0?"}
    N4 -- True --> N9
    N4 -- False --> N5{"N5: amount > transferLimit?"}
    N5 -- True --> N9
    N5 -- False --> N6{"N6: amount > balance?"}
    N6 -- True --> N9
    N6 -- False --> N7{"N7: targetAccount == null?"}
    N7 -- True --> N9
    N7 -- False --> N8{"N8: target.getStatus().equals(&quot;Closed&quot;)?"}
    N8 -- True --> N9
    N8 -- False --> N10["N10: this.balance -= amount;"]
    N10 --> N11["N11: targetAccount.deposit(amount);"]
    N11 --> N12["N12: return true;"]
    N9 --> N13(["N13: End"])
    N12 --> N13
```

### Node-to-Line Mapping

| Node | Type | Code / Statement | Source Line |
| :--- | :--- | :--- | :--- |
| `N1` | Start | `public boolean transfer(Account targetAccount, double amount, double transferLimit)` | `Account.java:39` |
| `N2` | Decision | `status.equals("Closed")` | `Account.java:40` |
| `N3` | Decision | `status.equals("Suspended")` | `Account.java:40` |
| `N4` | Decision | `amount <= 0` | `Account.java:43` |
| `N5` | Decision | `amount > transferLimit` | `Account.java:43` |
| `N6` | Decision | `amount > balance` | `Account.java:43` |
| `N7` | Decision | `targetAccount == null` | `Account.java:46` |
| `N8` | Decision | `targetAccount.getStatus().equals("Closed")` | `Account.java:46` |
| `N9` | Statement | `return false;` | `Account.java:41, 44, 47` |
| `N10` | Statement | `this.balance -= amount;` | `Account.java:50` |
| `N11` | Statement | `targetAccount.deposit(amount);` | `Account.java:51` |
| `N12` | Statement | `return true;` | `Account.java:52` |
| `N13` | End | Method exit | `Account.java:53` |

### Cyclomatic Complexity

- Nodes ($N$) = **13**
- Edges ($E$) = **19**
- Predicate nodes ($P$) = **7** (`N2`–`N8`)
- $V(G) = E - N + 2 = 19 - 13 + 2 = \mathbf{8}$ (equivalently $P + 1 = 7 + 1 = \mathbf{8}$)

### Basis Paths & Test Traceability

| Path ID | Independent Path | Covering JUnit Test(s) |
| :--- | :--- | :--- |
| **P1** | `N1 -> N2 (True) -> N9 -> N13` | `testTransfer_ClosedSourceAccount_ReturnsFalse` |
| **P2** | `N1 -> N2 (False) -> N3 (True) -> N9 -> N13` | `testTransfer_SuspendedSourceAccount_ReturnsFalse` |
| **P3** | `N1 -> ... -> N3 (False) -> N4 (True) -> N9 -> N13` | `testTransfer_NegativeAmount_ReturnsFalse`, `testTransfer_ZeroAmount_ReturnsFalse` |
| **P4** | `N1 -> ... -> N4 (False) -> N5 (True) -> N9 -> N13` | `testTransfer_ExceedsTransferLimit_ReturnsFalse` |
| **P5** | `N1 -> ... -> N5 (False) -> N6 (True) -> N9 -> N13` | `testTransfer_ExceedsBalance_ReturnsFalse` |
| **P6** | `N1 -> ... -> N6 (False) -> N7 (True) -> N9 -> N13` | `testTransfer_NullTargetAccount_ReturnsFalse` |
| **P7** | `N1 -> ... -> N7 (False) -> N8 (True) -> N9 -> N13` | `testTransfer_ClosedTargetAccount_ReturnsFalse` |
| **P8** | `N1 -> ... -> N8 (False) -> N10 -> N11 -> N12 -> N13` | `testTransfer_ValidAmount_ReturnsTrue`, `testTransfer_ExactLimitAndBalanceBoundary_ReturnsTrue`; `testTransfer_UnverifiedSourceAccount_ReturnsFalse` (Fail — `TX14` / `OBS-02`), `testTransfer_UnverifiedTargetAccount_ReturnsFalse` (Fail — `TX15` / `OBS-03`) |

> **State-diagram alignment note:** `Account.transfer` checks `Closed`/`Suspended` on the sender and `null`/`Closed` on the recipient, but omits `"Unverified"` on both sides. Transfers involving an `"Unverified"` sender or recipient therefore fall through to `P8`, which `WB44` (`TX14`) and `WB45` (`TX15`) flag as `OBS-02` and `OBS-03`.

---

## 4. `Account.updateStatus(String trigger)` (Lines 55–73)

### Control Flow Graph

```mermaid
flowchart TD
    N1(["N1: Start updateStatus(trigger)"]) --> N2{"N2: switch (trigger)"}
    N2 -- "&quot;Verify&quot;" --> N3{"N3: status.equals(&quot;Unverified&quot;)?"}
    N3 -- True --> N4["N4: status = &quot;Verified&quot;;"]
    N3 -- False --> N11(["N11: End"])
    N4 --> N11
    N2 -- "&quot;Violation&quot;" --> N5{"N5: status.equals(&quot;Verified&quot;)?"}
    N5 -- True --> N6["N6: status = &quot;Suspended&quot;;"]
    N5 -- False --> N11
    N6 --> N11
    N2 -- "&quot;AdminAction&quot;" --> N7["N7: status = &quot;Closed&quot;;"]
    N7 --> N11
    N2 -- "&quot;Appeal&quot;" --> N8{"N8: status.equals(&quot;Suspended&quot;)?"}
    N8 -- True --> N9["N9: status = &quot;Verified&quot;;"]
    N8 -- False --> N11
    N9 --> N11
    N2 -- "default" --> N10["N10: No change (break)"]
    N10 --> N11
```

### Node-to-Line Mapping

| Node | Type | Code / Statement | Source Line |
| :--- | :--- | :--- | :--- |
| `N1` | Start | `public void updateStatus(String trigger)` | `Account.java:55` |
| `N2` | Decision | `switch (trigger)` | `Account.java:56` |
| `N3` | Decision | `if (this.status.equals("Unverified"))` (`case "Verify"`) | `Account.java:58` |
| `N4` | Statement | `this.status = "Verified";` | `Account.java:58` |
| `N5` | Decision | `if (this.status.equals("Verified"))` (`case "Violation"`) | `Account.java:61` |
| `N6` | Statement | `this.status = "Suspended";` | `Account.java:61` |
| `N7` | Statement | `this.status = "Closed";` (`case "AdminAction"`) | `Account.java:64` |
| `N8` | Decision | `if (this.status.equals("Suspended"))` (`case "Appeal"`) | `Account.java:67` |
| `N9` | Statement | `this.status = "Verified";` | `Account.java:67` |
| `N10` | Statement | `default: break;` (no change) | `Account.java:69–71` |
| `N11` | End | Method exit | `Account.java:73` |

### Cyclomatic Complexity

- Nodes ($N$) = **11**
- Edges ($E$) = **17**
- Decision points: `switch` with 5 outgoing branches (`N2`) + 3 `if` predicates (`N3`, `N5`, `N8`)
- $V(G) = E - N + 2 = 17 - 11 + 2 = \mathbf{8}$

### Basis Paths & Test Traceability

| Path ID | Independent Path | Covering JUnit Test(s) |
| :--- | :--- | :--- |
| **P1** | `N1 -> N2 ("Verify") -> N3 (True) -> N4 -> N11` | `testUpdateStatus_VerifyFromUnverified_TransitionsToVerified` |
| **P2** | `N1 -> N2 ("Verify") -> N3 (False) -> N11` | `testUpdateStatus_VerifyFromVerified_RemainsUnchanged` |
| **P3** | `N1 -> N2 ("Violation") -> N5 (True) -> N6 -> N11` | `testUpdateStatus_ViolationFromVerified_TransitionsToSuspended` |
| **P4** | `N1 -> N2 ("Violation") -> N5 (False) -> N11` | `testUpdateStatus_ViolationFromUnverified_RemainsUnchanged` |
| **P5** | `N1 -> N2 ("AdminAction") -> N7 -> N11` | `testUpdateStatus_AdminAction_TransitionsToClosed` |
| **P6** | `N1 -> N2 ("Appeal") -> N8 (True) -> N9 -> N11` | `testUpdateStatus_AppealFromSuspended_TransitionsToVerified` |
| **P7** | `N1 -> N2 ("Appeal") -> N8 (False) -> N11` | `testUpdateStatus_AppealFromClosed_RemainsUnchanged` |
| **P8** | `N1 -> N2 (default) -> N10 -> N11` | `testUpdateStatus_InvalidTrigger_RemainsUnchanged` |

> **State-diagram alignment note:** The CFG above reflects the current one-argument `updateStatus(String trigger)` implementation, which executes transitions unconditionally without checking external guard conditions (KYC approval, rejection/closure reason, violation evidence, or appeal approval and fee payment). Tests `WB23`–`WB30` verify post-approval branch coverage (`ST01`–`ST17`), while `WB49`–`WB54` (`GC02`–`GC07` / `DEF-06`) fail when triggers are invoked without proof. Direct `setStatus` bypasses are similarly caught by `WB46` (`ST18` / `DEF-03`) and `WB47` (`ST19` / `DEF-04`).
