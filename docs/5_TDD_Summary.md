# Section E | Client credit score check

The [service](../src/main/java/com/bank/CreditScoreService.java) answers one question. Does the account status and credit score permit this request? The caller remains responsible for validating the amount, balance and daily transfer limit.

## Test plan and expected behavior

Run the [JUnit tests](../src/test/java/com/bank/tdd/CreditScoreServiceTest.java) with `mvn test -Dtest=CreditScoreServiceTest`. Each pair below gives the score followed by the dollar amount. Each row uses a fresh service for each case except the last row, which deliberately reuses one instance.

| Account | Inputs | Expected result |
| --- | --- | --- |
| Closed | (299, 50.00), (850, 700.00) | Reject before validating the score |
| Suspended | (851, 50.00), (850, 700.00) | Reject before validating the score |
| Verified | (299, 500.00), (851, 500.01) | Throw the range exception |
| Verified | (300, 499.99), (599, 500.00) | Approve with an empty message |
| Verified | (300, 700.00), (599, 500.01) | Reject with the credit denial message |
| Verified | (600, 500.01), (850, 1000.00) | Approve with an empty message |
| Verified | (599, 500.01) then (600, 500.01) | Reject, then approve and clear the earlier message |

An invalid score raises `IllegalArgumentException` with the message `Invalid credit score. Score must be between 300 and 850.`

Only a low score on a high-value request sets `getFailureMsg()` to `Transaction denied: Credit score below 600 threshold for high-value requests.` Account status rejections leave the message empty.

## Starter stub

The original class in commit `d7ff1cb` contained no methods.

```java
package com.bank;

public class CreditScoreService {
    // Starter stub class for TDD credit score evaluation
}
```

The [full implementation](../src/main/java/com/bank/CreditScoreService.java) is the executable version of the feature.

## TDD summary

The first tests covered account status, score validity and the high-value rule. The next round held the amount at $500.01 and changed the score from 599 to 600. Running those requests on the same instance exposed a stale denial message that isolated tests missed.

The service now clears the message at the start of every call. It rejects Closed and Suspended accounts before evaluating the score. The one-cent difference between $500.00 and $500.01 tests the amount threshold independently of the score threshold.
