# Manual Test Cases

## Index

| ID | Title | Priority | Type |
|---|---|---|---|
| TC-001 | Security below target allocation is bought | P1 | Positive / Functional |
| TC-002 | Security above target allocation is sold | P1 | Positive / Functional |
| TC-003 | Security exactly at target allocation is held | P1 | Positive / Functional |
| TC-004 | Complete assessment portfolio | P1 | Positive / Acceptance |
| TC-005 | Multiple securities with different unit prices | P2 | Positive / Functional |
| TC-006 | Fractional raw quantities rounded to whole shares | P2 | Positive / Calculation |
| TC-007 | Zero total assets | P2 | Negative |
| TC-008 | Negative total assets | P2 | Negative |
| TC-009 | Zero unit price | P1 | Negative |
| TC-010 | Negative unit price | P2 | Negative |
| TC-011 | Negative target percentage | P2 | Negative |
| TC-012 | Negative current percentage | P2 | Negative |
| TC-013 | Missing security data | P2 | Negative |
| TC-014 | Empty portfolio | P2 | Negative |
| TC-015 | Invalid numeric values | P2 | Negative / Data validation |
| TC-016 | Zero current allocation | P2 | Boundary |
| TC-017 | Zero target allocation | P2 | Boundary |
| TC-018 | Very small positive variance | P2 | Boundary |
| TC-019 | Very small negative variance | P2 | Boundary |
| TC-020 | High unit price gives a very small quantity | P3 | Boundary |
| TC-021 | Rounding boundary cases | P1 | Boundary / Calculation |
| TC-022 | Percentages equal to 100% | P2 | Boundary |
| TC-023 | Percentages exceeding 100% | P3 | Boundary / Negative |
| TC-024 | Every input security appears in the output | P1 | Data integrity |
| TC-025 | No duplicate securities in the output | P1 | Data integrity |
| TC-026 | Correct action for every security | P1 | Data integrity |
| TC-027 | Correct number of shares for every security | P1 | Data integrity |
| TC-028 | Buys and sells offset when both allocations total the same | P3 | Data integrity / Invariant |
| TC-029 | Variance too small to produce one share unit | P3 | Boundary |
| TC-030 | Security symbols that differ only by case or whitespace | P3 | Data validation |

Priority: P1 = must pass for acceptance, P2 = important, P3 = nice to have / pending clarification.

## TC-001 - Security below target allocation is bought

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Positive / Functional |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. ACME: target 25%, current 15%, price 100. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | ACME: BUY 100 shares (variance -10% = 10,000 / 100). |
| **Requirement / rule covered** | R-3, R-5, R-6, A-1..A-4 |
| **Automation** | Automated: RebalancingCalculationTest.isBoughtSecurityBelowTarget (smoke) |

## TC-002 - Security above target allocation is sold

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Positive / Functional |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. ACME: target 15%, current 25%, price 100. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | ACME: SELL 100 shares (variance +10% = 10,000 / 100). |
| **Requirement / rule covered** | R-4, R-5, R-6, A-1..A-4 |
| **Automation** | Automated: RebalancingCalculationTest.isSoldSecurityAboveTarget (smoke) |

## TC-003 - Security exactly at target allocation is held

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Positive / Functional |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. ACME: target 20%, current 20%, price 100. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | ACME: HOLD, 0 shares. No BUY/SELL instruction. |
| **Requirement / rule covered** | R-5, A-7 |
| **Automation** | Automated: RebalancingCalculationTest.isHeldSecurityAtTarget (smoke) |

## TC-004 - Complete assessment portfolio

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Positive / Acceptance |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Account ABC, total assets 100,000. IBM 20/10/$150; MSFT 20/20/$90; ORCL 20/30/$220; AAPL 20/20/$450; HD 20/20/$70 (target % / current % / price). |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | IBM: BUY 67 (10,000 / 150 = 66.67, rounded to a whole share). ORCL: SELL 45 (10,000 / 220 = 45.45). MSFT, AAPL, HD: HOLD 0. Exactly five securities in the output. ASSUMES whole shares (A-1) - CLARIFICATION REQUIRED (Q-1, Q-2). |
| **Requirement / rule covered** | R-1..R-6, A-1..A-5 |
| **Automation** | Automated: RebalancingCalculationTest.requiresBuyIbmAndSellOrcl (smoke) |

## TC-005 - Multiple securities with different unit prices

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Positive / Functional |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 200,000. A: 40/30/$80; B: 30/35/$60; C: 30/35/$12.50. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | A: BUY 250. B: SELL 167 (166.67 rounded). C: SELL 800. Buy value (20,000) equals sell value (167 x 60 + 800 x 12.50 = 20,020) within rounding tolerance (20 difference, 76.25 allowed). |
| **Requirement / rule covered** | R-3..R-6, A-1..A-5 |
| **Automation** | Automated: RebalancingCalculationTest.producesExpectedTrades [Different unit prices, balanced securities]; OutputIntegrityTest.buysSecurityOffsetSells |

## TC-006 - Fractional raw quantities rounded to whole shares

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Positive / Calculation |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Scenario 1: total 250,000; X: target 12.5%, current 10%, price 33. Scenario 2: total 80,000; Y: target 5%, current 7.5%, price 45.5. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | X: BUY 189 (6,250 / 33 = 189.39...). Y: SELL 44 (2,000 / 45.5 = 43.956...). ASSUMES whole shares (A-1, A-2) - confirm with Q-1, Q-2. With fractional shares the values would be 189.3939 and 43.9560. |
| **Requirement / rule covered** | R-6, A-1, A-2 |
| **Automation** | Automated: RebalancingCalculationTest.producesExpectedTrades [Fractional BUY, Fractional SELL] |

## TC-007 - Zero total assets

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 0. IBM 20/10/$150. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. |
| **Requirement / rule covered** | A-6, Q-9 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [Zero total assets] |

## TC-008 - Negative total assets

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets -100,000. IBM 20/10/$150. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. |
| **Requirement / rule covered** | A-6, Q-9 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [Negative total assets] |

## TC-009 - Zero unit price

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. IBM 20/10/$0. (Division by zero risk.) |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. Specifically there must be no crash, no infinite or NaN quantity. |
| **Requirement / rule covered** | A-6, Q-8 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [Zero unit price] |

## TC-010 - Negative unit price

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. IBM 20/10/$-150. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. A negative price must not silently flip BUY into SELL. |
| **Requirement / rule covered** | A-6, Q-8 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [Negative unit price] |

## TC-011 - Negative target percentage

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. IBM target -20%, current 10%, price 150. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. |
| **Requirement / rule covered** | A-6, Q-5 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [Negative target percentage] |

## TC-012 - Negative current percentage

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. IBM target 20%, current -10%, price 150. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. |
| **Requirement / rule covered** | A-6, Q-5 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [Negative current percentage] |

## TC-013 - Missing security data

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Separate runs, each omitting ONE value for IBM: symbol, target %, current %, unit price; and a run omitting total assets. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. |
| **Requirement / rule covered** | A-6, Q-10 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [Missing total assets, Missing unit price, Missing target percentage, Missing current percentage, Missing security symbol] |

## TC-014 - Empty portfolio

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. No securities. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. (An empty trade list could also be a legitimate answer - Q-10.) |
| **Requirement / rule covered** | A-6, Q-10 |
| **Automation** | Automated: RebalancingNegativeTest.isRejectedInvalidInput [the two scenarios with an empty and a null securities list] |

## TC-015 - Invalid numeric values

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Negative / Data validation |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Non-numeric or malformed values, one per run, in each numeric field: 'abc', empty string, 'NaN', '1e3', '12,5' (comma decimal), '1 000', '--5', a value with 20 decimal places, an extremely large number. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Behaviour not defined by the assessment. ASSUMED (A-6): the request is rejected with an error naming the field and no trades are produced. CLARIFICATION REQUIRED (Q-5..Q-9) before treating a mismatch as a defect. Applies only where free-form entry is possible (UI or raw JSON); typed Java models cannot represent these, so this stays MANUAL until a real interface exists. |
| **Requirement / rule covered** | A-6, Q-14 |
| **Automation** | Manual only (not representable in the typed BigDecimal models) |

## TC-016 - Zero current allocation

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Boundary |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. Z: target 20%, current 0%, price 200. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Z: BUY 100 (20,000 / 200). |
| **Requirement / rule covered** | R-3, A-4 |
| **Automation** | Automated: RebalancingBoundaryTest.producesExpectedTrades |

## TC-017 - Zero target allocation

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Boundary |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. Z: target 0%, current 20%, price 200. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Z: SELL 100 (liquidate the whole position). |
| **Requirement / rule covered** | R-4, A-4 |
| **Automation** | Automated: RebalancingBoundaryTest.producesExpectedTrades |

## TC-018 - Very small positive variance

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Boundary |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. T: target 20%, current 20.01%, price 220. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | T: the raw quantity is 10 / 220 = 0.045..., which rounds to 0 whole shares. ASSUMED (A-10): HOLD, 0 shares, with the variance still reported as +0.01. CLARIFICATION REQUIRED (Q-12): SELL with zero shares or an error would also be possible. |
| **Requirement / rule covered** | R-4, A-2, A-10, Q-12 |
| **Automation** | Automated: RebalancingBoundaryTest.producesExpectedTrades |

## TC-019 - Very small negative variance

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Boundary |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. T: target 20%, current 19.99%, price 150. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | T: the raw quantity is 10 / 150 = 0.066..., which rounds to 0 whole shares. ASSUMED (A-10): HOLD, 0 shares, with the variance still reported as -0.01. CLARIFICATION REQUIRED (Q-12). |
| **Requirement / rule covered** | R-3, A-2, A-10, Q-12 |
| **Automation** | Automated: RebalancingBoundaryTest.producesExpectedTrades |

## TC-020 - High unit price gives a very small quantity

| Field | Detail |
|---|---|
| **Priority** | P3 |
| **Test type** | Boundary |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. BRK: target 1%, current 0%, price 600,000. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | BRK: the raw quantity is 1,000 / 600,000 = 0.0016..., which rounds to 0 whole shares. ASSUMED (A-10): HOLD, 0 shares (a BUY cannot buy less than one whole share). CLARIFICATION REQUIRED (Q-1, Q-12). Quantity not displayed in scientific notation (e.g. 1.7E-3). |
| **Requirement / rule covered** | R-6, A-2, A-10, Q-12 |
| **Automation** | Automated: RebalancingBoundaryTest.producesExpectedTrades |

## TC-021 - Rounding boundary cases

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Boundary / Calculation |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Price 100, target 1%, current 0%; total assets 123,456.40 / 123,456.50 / 123,456.60 (raw quantity 12.34564 / 12.34565 / 12.34566). Repeat the middle case as SELL (target 0%, current 1%). Also total 100, price 20,000 (raw 0.00005). |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | BUY 12 / 12 / 12; SELL 12; HOLD 0 (raw 0.00005 rounds to zero shares, A-10). ASSUMES whole shares and HALF_UP (A-1..A-3) - CLARIFICATION REQUIRED (Q-1..Q-4). With whole shares none of these raw values is an exact tie, so this case checks rounding to the nearest share but **cannot distinguish HALF_UP from HALF_EVEN**; to do that add a case whose raw quantity ends in exactly .5 (e.g. total 100,000, target 0%, current 0.25%, price 100: raw 2.5, HALF_UP gives 3, HALF_EVEN gives 2). If fractional shares are confirmed, the original 4 dp expectations apply (12.3456 / 12.3457 / 12.3457; SELL 12.3457; 0.0001). |
| **Requirement / rule covered** | A-1..A-3, A-10 |
| **Automation** | Automated: RebalancingBoundaryTest.roundsHalfUpToFourDecimals (the method name is stale: it now checks whole-share rounding) |

## TC-022 - Percentages equal to 100%

| Field | Detail |
|---|---|
| **Priority** | P2 |
| **Test type** | Boundary |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. (a) Z: target 100%, current 0%, price 400. (b) Z: target 100%, current 100%, price 400. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | (a) BUY 250. (b) HOLD 0. |
| **Requirement / rule covered** | R-1, R-2 |
| **Automation** | Automated: RebalancingBoundaryTest.producesExpectedTrades |

## TC-023 - Percentages exceeding 100%

| Field | Detail |
|---|---|
| **Priority** | P3 |
| **Test type** | Boundary / Negative |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100,000. (a) one security target 120%, current 100%, price 100. (b) two securities with targets 60% + 60%. (c) current percentages summing to 110%. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | NOT DEFINED. CLARIFICATION REQUIRED (Q-6, Q-7). Record the actual behaviour (rejected / calculated / capped). Informational only: pure formula application would give (a) BUY 200 - this is NOT an expected result. |
| **Requirement / rule covered** | R-1, R-2, Q-6, Q-7 |
| **Automation** | Not automated until Q-6/Q-7 are answered |

## TC-024 - Every input security appears in the output

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Data integrity |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Assessment portfolio (TC-004) and the mixed-price portfolio (TC-005). |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Output contains exactly the input securities; none missing, none added. |
| **Requirement / rule covered** | R-6 |
| **Automation** | Automated: OutputIntegrityTest.isOutputCompleteAndConsistent |

## TC-025 - No duplicate securities in the output

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Data integrity |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Same as TC-024. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Each security appears exactly once. |
| **Requirement / rule covered** | R-6 |
| **Automation** | Automated: OutputIntegrityTest.isOutputCompleteAndConsistent |

## TC-026 - Correct action for every security

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Data integrity |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Same as TC-024. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Action follows the sign of (current - target): negative BUY, positive SELL, zero HOLD. |
| **Requirement / rule covered** | R-3, R-4 |
| **Automation** | Automated: OutputIntegrityTest.isOutputCompleteAndConsistent; calculation tests |

## TC-027 - Correct number of shares for every security

| Field | Detail |
|---|---|
| **Priority** | P1 |
| **Test type** | Data integrity |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Same as TC-024. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Quantity matches the hand-calculated value for each security (whole shares); HOLD has exactly zero; BUY/SELL quantities are positive (never signed). |
| **Requirement / rule covered** | R-6, A-1..A-3 |
| **Automation** | Automated: RebalancingCalculationTest, RebalancingBoundaryTest |

## TC-028 - Buys and sells offset when both allocations total the same

| Field | Detail |
|---|---|
| **Priority** | P3 |
| **Test type** | Data integrity / Invariant |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Assessment portfolio (targets and currents both sum to 100%). |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | Value bought (67 x 150 = 10,050) equals value sold (45 x 220 = 9,900) within rounding tolerance: the difference is 150 and the allowed tolerance is 490 (half a share x the sum of the five unit prices, 980; HOLD securities are included in the tolerance). |
| **Requirement / rule covered** | R-5 |
| **Automation** | Automated: OutputIntegrityTest.buysSecurityOffsetSells |

## TC-029 - Variance too small to produce one share unit

| Field | Detail |
|---|---|
| **Priority** | P3 |
| **Test type** | Boundary |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | Total assets 100. T: target 20%, current 20.01%, price 450 (raw quantity 0.0000222). |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | NOT DEFINED by the assessment. The quantity rounds to 0 - is the action SELL with zero shares, HOLD, or an error? ASSUMED (A-10): HOLD, 0 shares. CLARIFICATION REQUIRED (Q-12). |
| **Requirement / rule covered** | A-2, A-10, Q-12 |
| **Automation** | Not automated as a separate case; the same assumption (A-10) is exercised by TC-018, TC-019, TC-020 and TC-021 |

## TC-030 - Security symbols that differ only by case or whitespace

| Field | Detail |
|---|---|
| **Priority** | P3 |
| **Test type** | Data validation |
| **Preconditions** | Rebalancing function reachable through the real interface (UI/API - not yet provided, see Q-15); account ABC can be created or loaded. |
| **Test data** | IBM and ibm (and 'IBM ') in the same portfolio. |
| **Test steps** | 1. Load or enter the test data. 2. Run the rebalancing calculation. 3. Record the action and share quantity returned for every security. 4. Compare with the expected result. |
| **Expected result** | NOT DEFINED. Same security or two? CLARIFICATION REQUIRED (Q-13). The stand-in (`ReferenceRebalancingAdapter`) compares symbols exactly, so it treats them as different and accepts them (A-8). |
| **Requirement / rule covered** | A-8, Q-13 |
| **Automation** | Not automated until Q-13 is answered |