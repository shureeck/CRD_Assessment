# Portfolio Rebalancing - QA Automation Assessment

QA automation solution for the *Technical Assessment - Charles River Development / Alpha Platform Engineering*.
This is a **test project, not a product**. It is a Maven project that uses Spring Boot only to wire the test framework (configuration, dependency injection, properties); there is no business application in it.

> **Important:** the assessment provides no application, API, schema or environment. The class
> `ReferenceRebalancingAdapter` is a small, clearly labelled **demonstration stand-in. It is NOT the employer's
> application**, and passing tests against it says nothing about the real product. Expected values in the tests are
> hand-calculated literals and are never produced by the stand-in.

## 1. Overview

- Manual test strategy, 30 manual test cases, assumptions and open questions, and an API extension template (`docs/`).
- A Maven + Java + Spring Boot + TestNG + AssertJ framework whose tests talk to the system only through one interface, `RebalancingClient`.
- A swap-in design: replace the stand-in with a REST Assured or UI client by adding a bean to `RebalancingConfiguration` and switching the `rebalancing.client` property, without changing any test (`docs/api-extension.md`).

## 2. Assessment summary

Account **ABC**, total assets **$100,000**:

| Security | Target % | Current % | Variance | Unit price |
|---|---:|---:|---:|---:|
| IBM | 20 | 10 | -10 | $150 |
| MSFT | 20 | 20 | 0 | $90 |
| ORCL | 20 | 30 | +10 | $220 |
| AAPL | 20 | 20 | 0 | $450 |
| HD | 20 | 20 | 0 | $70 |

Negative variance: buy. Positive variance: sell. Task: determine the trades that bring variance to zero, and design manual and automated tests that validate the shares to buy or sell per security.

## 3. Business calculation rules (initial interpretation)

```
Variance     = Current % - Target %
Trade amount = Total assets x |Variance| / 100
Shares       = Trade amount / Unit price      (rounded once, at the end: to WHOLE shares, HALF_UP)
Action       = HOLD if the rounded Shares = 0 (this includes variance = 0), otherwise BUY (variance < 0) or SELL (variance > 0)
```

| Security | Action | Expected shares |
|---|---|---:|
| IBM | BUY | 67 (10,000 / 150 = 66.67) |
| MSFT | HOLD | 0 |
| ORCL | SELL | 45 (10,000 / 220 = 45.45) |
| AAPL | HOLD | 0 |
| HD | HOLD | 0 |

With whole shares the trades do not bring the variance exactly to zero (IBM: 67 x $150 = $10,050 instead of $10,000). If the product supports fractional shares the quantities would be 66.6667 and 45.4545; this is the first open question (Q-1).

## 4. Assumptions (NOT confirmed business rules)

Whole shares only (quantities rounded to integers); HALF_UP rounding; a quantity that rounds to zero is a HOLD; variance in percentage points; each security calculated independently against total assets; invalid input is rejected with the offending field named (`totalAsset`, `securities`, `security`, `targetPercent`, `currentPercent`, `unitPrice`). Full list and 17 open questions: [`docs/assumptions-and-open-questions.md`](docs/assumptions-and-open-questions.md).

## 5. Technology stack

| Technology | Use |
|---|---|
| Java 25 (`java.version` / `maven.compiler.release` = 25) | Language. Records, switch expressions and Lombok are used. |
| Maven 3.9+ | Build |
| Spring Boot 3.5.16 (`spring-boot-starter-parent`) | Dependency injection, `application.properties`, `@SpringBootTest` context for the tests |
| Lombok 1.18.48 | Boilerplate reduction (`@Builder`, `@Getter`, `@RequiredArgsConstructor`, `@Slf4j`, ...) |
| TestNG 7.12.0 | Test framework (groups, DataProviders), run through `AbstractTestNGSpringContextTests` |
| AssertJ 3.27.7 | Assertions (including soft assertions) |
| Surefire 3.6.1 | Runs the tests |

Not included on purpose: REST Assured (no API contract; see `docs/api-extension.md`) and Allure (extra agent/CLI for no benefit at this size).

## 6. Project structure

```
project-root/
├── docs/                  # Test strategy, manual test cases, assumptions,
│                          # open questions and API extension documentation
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── org/example/
    │   │       ├── clients/       # Rebalancing client interface and rejection exceptions
    │   │       ├── adapters/      # Reference adapter (demonstration stand-in, not SUT)
    │   │       ├── config/        # Client selection and application configuration
    │   │       ├── models/        # Request, response and security data models
    │   │       ├── assertions/    # Reusable AssertJ assertion helpers
    │   │       └── test_models/   # Test scenarios, expected trades and security fixtures
    │   │
    │   └── resources/             # Application configuration properties
    │
    └── test/
        ├── java/
        │   └── org/example/
        │       ├── testdata/      # Valid and invalid scenarios with expected values
        │       └── tests/         # Calculation, boundary, negative and output integrity tests
        │
        └── resources/             # Test resources (no suite XML files)
        
```

Note: the test-support code (`assertions`, `test_models`, the stand-in) lives under `src/main`, so it is compiled with the main sources. Only the scenario data and the test classes are under `src/test`.

## 7. Prerequisites

- **JDK 25** (`java -version` must report 25). Maven uses `release 25`, so an older JDK will fail to compile.
- **Maven 3.9+** (`mvn -version`).
- Internet access the first time, to download dependencies.

## 8. Running tests

There are no suite XML files. All tests are TestNG classes found by Surefire, and subsets are selected by TestNG group with the Surefire `groups` property.

```bash
mvn clean test                          # everything
mvn clean test -Dgroups=smoke           # smoke
mvn clean test -Dgroups=regression      # regression
mvn clean test -Dgroups=negative        # negative
```

Configuration is read from `src/main/resources/application.properties` (`rebalancing.client=reference`, `test.account=ABC`) and can be overridden on the command line, for example `-Drebalancing.client=reference`.

## 9. Running individual groups

Same pattern, one group per run: `smoke`, `regression`, `positive`, `negative`, `boundary`, `calculation`, `assumption`.
To run everything except the tests that depend on unconfirmed invalid-input behaviour (the `assumption` group):

```bash
mvn clean test -DexcludedGroups=assumption
```

Expected number of test invocations, counted from the source (not from an executed run):

| Selection | Invocations |
|---|---:|
| full suite | 61 |
| `smoke` | 4 |
| `regression` | 57 |
| `positive` | 30 |
| `negative` (= `assumption`) | 15 |
| `boundary` | 12 |
| `calculation` | 27 |
| everything except `assumption` | 46 |

If your numbers differ, check the DataProvider lists in `CalculationScenarios` and `InvalidScenarios` first.

## 10. Interpreting results

- Surefire prints `Tests run / Failures / Errors / Skipped`; reports are in `target/surefire-reports`.
- `BaseRebalancingTest` logs `START <method> [parameters]` and `END <method> -> PASS/FAIL/SKIP` for every test; DataProvider rows are identified by their scenario name (e.g. *Fractional BUY*).
- Calculation failures list **every** mismatch (action and quantity per security) together, because the assertions use AssertJ soft assertions.
- A failure in the `assumption` group means "behaviour differs from my assumption", **not** automatically a defect - check the open question first.
- Each test gets a new `RebalancingClient` (a prototype-scoped bean) that is closed after the test.

## 11. Current limitations

- No real system under test: nothing here verifies the employer's application.
- The stand-in encodes my assumptions, so passing proves the framework and the arithmetic only.
- Invalid-input expectations are assumed; invalid numeric formats (letters, `NaN`) are manual-only (TC-015).
- Tests assert the **action** and **share quantity** per security. The `targetVariance` value in the response is not compared with the expected literal, although `ExpectedTrade` carries one. The integrity test derives the expected action from the response's own `targetVariance` and quantity.
- The rounding scenarios contain no raw quantity ending in exactly .5, so with whole shares they cannot tell HALF_UP from HALF_EVEN. Add a tie scenario (e.g. total 100,000, target 0%, current 0.25%, price 100: raw 2.5, HALF_UP gives 3) before relying on this.
- Some names, comments and descriptions in the code still describe the earlier 4-decimal behaviour (e.g. scenario names *Rounding: 12.34565 tie rounds up (HALF_UP)*, the description of `RebalancingBoundaryTest.roundsHalfUpToFourDecimals`, the Javadoc in `CalculationScenarios`, `ReferenceRebalancingAdapter` and `RebalanceAssertions`). Behaviour and expected values are whole-share; the names have not been changed.
- No API/UI tests, no performance or security tests.
- The README and `docs/` were aligned with the current source by reading it; I have not confirmed a `mvn clean test` run (Section 13). Run it yourself before relying on the results.

## 12. Connecting a real application later

1. Obtain the interface contract (Q-15 in the open questions).
2. Implement `RebalancingClient` for it (REST Assured, UI driver, ...), in `adapters/`.
3. Add a `@Bean` for it to `RebalancingConfiguration` with `@ConditionalOnProperty(name = "rebalancing.client", havingValue = "<name>")`, and run with `-Drebalancing.client=<name>` (or set it in `application.properties`).
4. Re-baseline the `assumption` group against real behaviour.

Details and a clearly marked template: [`docs/api-extension.md`](docs/api-extension.md).

## 13. What has and has not been verified

| Check | Result |
|---|---|
| Expected shares and actions for all 19 valid scenarios (including IBM 67 / ORCL 45 / HOLD) recalculated independently (Python `Decimal`, whole shares, HALF_UP, HOLD when the quantity rounds to zero) | Done, all match |
| Buy/sell offset invariant (tolerance = half a share x unit price per security) recalculated for the 4 balanced scenarios | Done, all within tolerance (assessment portfolio: difference 150, tolerance 490) |
| Whether the rounding scenarios would detect HALF_EVEN instead of HALF_UP | Checked: **they would not** (no exact .5 tie with whole shares) |
| Number of invocations per group (Section 9) counted from the DataProvider lists and `@Test(groups = ...)` annotations | Done, consistent with Section 9 |
| Documentation (README, `docs/`) compared with the current class names, packages, method names, properties and dependency versions | Done |
| `mvn clean test` | **NOT confirmed** (no Maven or network in the review environment) |
| Compilation on JDK 25 and Spring context start-up | **NOT confirmed** |
| Surefire `-Dgroups` / `-DexcludedGroups` selection with the TestNG provider, and the counts in Section 9 as actually executed | **NOT confirmed** |

After running `mvn clean test`, update the last three rows with the real results.
 