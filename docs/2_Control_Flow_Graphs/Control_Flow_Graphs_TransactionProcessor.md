# Control Flow Graph — `TransactionProcessor.validateTransactionMetrics()`

Source file: [TransactionProcessor.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/main/java/com/bank/TransactionProcessor.java)  
White-box test suite: [TransactionProcessorTest.java](file:///c:/Users/AHash/OneDrive/Desktop/aaa/Testing/Project/SW-Testing/src/test/java/com/bank/whitebox/TransactionProcessorTest.java)

Visual exports in this folder:
- `CFG_TransactionProcessor_validateTransactionMetrics.png`
- `CFG_TransactionProcessor_validateTransactionMetrics.svg`
- `CFG_TransactionProcessor_validateTransactionMetrics.drawio`

---

## `TransactionProcessor.validateTransactionMetrics(double amount, double balance, String status, int creditScore)` (Lines 5–20)

### Control Flow Graph

```mermaid
flowchart TD
    N1(["N1: Start validateTransactionMetrics(...)"]) --> N2{"N2: status.equals(&quot;Closed&quot;)?"}
    N2 -- True --> N8["N8: return false;"]
    N2 -- False --> N3{"N3: amount <= 0?"}
    N3 -- True --> N8
    N3 -- False --> N4{"N4: status.equals(&quot;Suspended&quot;)?"}
    N4 -- True --> N5{"N5: amount > 100.0?"}
    N4 -- False --> N6{"N6: creditScore < 600?"}
    N5 -- True --> N8
    N5 -- False --> N6
    N6 -- True --> N7{"N7: amount > 500.0?"}
    N6 -- False --> N9["N9: return true;"]
    N7 -- True --> N8
    N7 -- False --> N9
    N8 --> N10(["N10: End"])
    N9 --> N10
```

### Node-to-Line Mapping

| Node | Type | Code / Statement | Source Line |
| :--- | :--- | :--- | :--- |
| `N1` | Start | `public static boolean validateTransactionMetrics(...)` | `TransactionProcessor.java:5` |
| `N2` | Decision | `status.equals("Closed")` | `TransactionProcessor.java:7` |
| `N3` | Decision | `amount <= 0` | `TransactionProcessor.java:10` |
| `N4` | Decision | `status.equals("Suspended")` | `TransactionProcessor.java:13` |
| `N5` | Decision | `amount > 100.0` | `TransactionProcessor.java:13` |
| `N6` | Decision | `creditScore < 600` | `TransactionProcessor.java:16` |
| `N7` | Decision | `amount > 500.0` | `TransactionProcessor.java:16` |
| `N8` | Statement | `return false;` | `TransactionProcessor.java:8, 11, 14, 17` |
| `N9` | Statement | `return true;` | `TransactionProcessor.java:19` |
| `N10` | End | Method exit | `TransactionProcessor.java:20` |

### Cyclomatic Complexity

- Nodes ($N$) = **10**
- Edges ($E$) = **15**
- Predicate nodes ($P$) = **6** (`N2`, `N3`, `N4`, `N5`, `N6`, `N7`)
- $V(G) = E - N + 2 = 15 - 10 + 2 = \mathbf{7}$ (equivalently $P + 1 = 6 + 1 = \mathbf{7}$)

### Basis Paths & Test Traceability

| Path ID | Independent Path | Covering JUnit Test(s) |
| :--- | :--- | :--- |
| **P1** | `N1 -> N2 (True) -> N8 -> N10` | `testClosedAccount` |
| **P2** | `N1 -> N2 (False) -> N3 (True) -> N8 -> N10` | `testNegativeAmount`, `testZeroAmount` |
| **P3** | `N1 -> N2 (False) -> N3 (False) -> N4 (True) -> N5 (True) -> N8 -> N10` | `testSuspendedOver100` |
| **P4** | `N1 -> N2 (False) -> N3 (False) -> N4 (False) -> N6 (True) -> N7 (True) -> N8 -> N10` | `testLowCreditOver500` |
| **P5** | `N1 -> N2 (False) -> N3 (False) -> N4 (False) -> N6 (False) -> N9 -> N10` | `testCreditScoreAt600Boundary`, `testValidTransaction`; `testUnverifiedAccount` (Fail — `OBS-04`) |
| **P6** | `N1 -> N2 (False) -> N3 (False) -> N4 (False) -> N6 (True) -> N7 (False) -> N9 -> N10` | `testLowCreditAt500Boundary` |
| **P7** | `N1 -> N2 (False) -> N3 (False) -> N4 (True) -> N5 (False) -> N6 (False) -> N9 -> N10` | `testSuspendedAt100Boundary` |
| *Extra* | `N1 -> N2 (False) -> N3 (False) -> N4 (True) -> N5 (False) -> N6 (True) -> N7 (False) -> N9 -> N10` | `testSuspendedLowCreditUnder100` |

> **State-diagram alignment note:** `TransactionProcessor.validateTransactionMetrics` has no `"Unverified"` predicate node, so an `"Unverified"` account with a positive amount and credit score `>= 600` falls through to `P5` (`return true`). White-box test `WB55` (`testUnverifiedAccount`) flags this missing guard as `OBS-04`.
