# Assumptions and Open Questions

The three categories are kept strictly apart:

1. **Requirements** - stated in the assessment.
2. **Assumptions** - decisions I made so tests could have concrete expected values. **Not confirmed.**
3. **Open questions** - what I would ask the product owner / developers.

## 1. Requirements stated in the assessment

| ID | Requirement |
|---|---|
| R-1 | *Target %* is the percentage of total assets that should be held in the security. |
| R-2 | *Current %* is the percentage of total assets currently held in the security. |
| R-3 | A **negative** target variance means shares need to be **bought**. |
| R-4 | A **positive** target variance means shares need to be **sold**. |
| R-5 | Determine the trades required to reach **zero** target variance. |
| R-6 | Validate the **total number of shares** to buy or sell for each security. |

Given data - account **ABC**, total assets **$100,000**:

| Security | Target % | Current % | Target variance | Unit price |
|---|---:|---:|---:|---:|
| IBM | 20 | 10 | -10 | $150 |
| MSFT | 20 | 20 | 0 | $90 |
| ORCL | 20 | 30 | +10 | $220 |
| AAPL | 20 | 20 | 0 | $450 |
| HD | 20 | 20 | 0 | $70 |

## 2. Assumptions (unconfirmed)

| ID | Assumption | Effect on tests |
|---|---|---|
| A-1 | Only **whole shares** are traded: the calculated quantity is rounded to an integer. | Expected quantities are integers (IBM 67, ORCL 45). If fractional shares are supported, **every** BUY/SELL expectation changes (IBM 66.6667, ORCL 45.4545, ...). |
| A-2 | Quantities have 0 decimal places (whole shares). | Changes every rounded expected value. |
| A-3 | Rounding mode is HALF_UP, applied once, at the end of the calculation. | Only changes results at an exact tie (a raw quantity ending in exactly .5, e.g. 2.5). **No current scenario contains such a tie**, so the suite cannot tell HALF_UP from HALF_EVEN yet. |
| A-4 | Variance is in percentage points and equals Current % - Target %. | Matches the sign convention shown in the table. |
| A-5 | Each security is calculated independently against total account assets, at the stated unit price. | No cross-security effects (cash, minimum lots). |
| A-6 | Invalid input is rejected with an error naming the offending field and produces no trades. The rules encoded in the stand-in: `totalAsset` > 0; `securities` present and not empty; every `security` symbol not blank and unique; `targetPercent` and `currentPercent` present and >= 0; `unitPrice` present and > 0. A duplicate symbol is reported against the field `securities`. | The whole `negative` / `assumption` group (15 scenarios). The assessment says nothing about this. |
| A-7 | Zero variance means action HOLD with exactly zero shares. | Output for already-balanced securities. |
| A-10 | If the quantity rounds to zero shares, the action is HOLD with zero shares, even though the variance is not zero. The response still reports the signed variance. | Tiny variances and very expensive securities (TC-018, TC-019, TC-020, TC-021, TC-029). See Q-12. |
| A-8 | Security symbols are compared exactly (case-sensitive, no trimming); a blank symbol is invalid. | Duplicate-symbol rule. |
| A-9 | The result contains, per security, the action, an absolute (never signed) share quantity (`sharesToBuy`, used for both BUY and SELL) and the signed `targetVariance` (which can be non-zero for a HOLD, see A-10). | Shape of every assertion (see Q-17). The tests currently assert action and quantity only. |

### Supporting observation (not proof)

Converting the given percentages to dollars and dividing by the unit price gives **non-integer current holdings**
(IBM 10,000 / 150 = 66.67 shares; MSFT 222.22; ORCL 136.36; AAPL 44.44; HD 285.71). That hints the sample data
was not designed around whole shares, which **argues against A-1** - but it does not confirm either way. With whole
shares the trades cannot bring variance exactly to zero (R-5): buying 67 IBM costs $10,050 instead of $10,000, and
selling 45 ORCL raises $9,900 instead of $10,000. This is the main reason to ask Q-1 and Q-2 first.

## 3. Calculation rules used

The same rules are implemented by `ReferenceRebalancingAdapter` (the stand-in). The expected values in the tests are literals and are not produced by that class.

```
Variance      = Current % - Target %                      (percentage points)
Trade amount  = Total assets x |Variance| / 100
Shares        = Trade amount / Unit price                  (rounded once, at the end: whole shares, HALF_UP)
Action        = HOLD if the rounded Shares = 0 (this includes variance = 0),
                otherwise BUY if variance < 0, SELL if variance > 0
```

Worked values (hand calculated and cross-checked independently of the Java code):

| Security | Variance | Amount | Shares (raw) | Action | Expected shares |
|---|---:|---:|---:|---|---:|
| IBM | -10 | $10,000 | 66.666666... | BUY | **67** |
| MSFT | 0 | $0 | 0 | HOLD | **0** |
| ORCL | +10 | $10,000 | 45.454545... | SELL | **45** |
| AAPL | 0 | $0 | 0 | HOLD | **0** |
| HD | 0 | $0 | 0 | HOLD | **0** |

## 4. Open questions for the product owner / development team

"Why it matters" explains how each answer changes expected results.

| ID | Question | Why it matters |
|---|---|---|
| Q-1 | Are fractional shares supported? | Decides whether 67 (assumed) or 66.6667 is correct for IBM. |
| Q-2 | If whole shares are required: round (assumed, A-3), floor or ceiling? What happens to the leftover cash? | IBM could be 66, 67, or 66.6667; trades may no longer exactly zero the variance (R-5 conflicts with whole shares). |
| Q-3 | If fractional shares are supported, what precision is required for share quantities? | Every expected value and the comparison tolerance. |
| Q-4 | Which rounding mode (HALF_UP, HALF_EVEN, truncate)? Is rounding applied once or per step? | Only tie values differ, so it is easy to miss without targeted tests. |
| Q-5 | Are negative percentages valid (e.g. short positions)? | Decides whether TC-011/012 are rejections or valid calculations. |
| Q-6 | Must target percentages sum to 100%? Can a single target exceed 100%? | Decides valid vs invalid for TC-022/023. |
| Q-7 | Must current percentages sum to 100%? What if they exceed 100%? | Same; also whether total assets and current % must agree. |
| Q-8 | How are zero or negative unit prices handled? | Division by zero; negative price flipping BUY to SELL. |
| Q-9 | How are zero or negative total assets handled? | Zero would yield all HOLD with zero shares - valid or an error? |
| Q-10 | What about missing fields, duplicate securities, empty portfolios? | Rejection vs empty result vs default values. |
| Q-11 | Are there minimum trade sizes, fees, lot sizes or trading restrictions? | Small trades (TC-018/019/020) may be suppressed or rounded up. |
| Q-12 | If the quantity rounds to zero shares, is the action still BUY/SELL, or HOLD (assumed, A-10), or an error? | TC-018, TC-019, TC-020, TC-029. |
| Q-13 | Are symbols case-insensitive? Are they trimmed? | TC-030. |
| Q-14 | Which numeric formats are accepted (decimal separator, max digits, scientific notation)? | TC-015, only testable on a real interface. |
| Q-15 | What is the interface under test (UI, REST API, batch file)? Environment, authentication, schema? | Determines the adapter, the tool (REST Assured vs UI), and what negative tests mean. |
| Q-16 | What does "total assets" include (cash, pending orders)? Which price and currency are used? | Changes the base for every percentage. |
| Q-17 | Is the output a signed quantity or an action plus an absolute quantity? Is variance an input or computed? | Shape of every assertion. |