package org.example.tests;

import org.example.models.RebalanceResponse;
import org.example.test_models.Scenario;
import org.testng.annotations.Test;

import static org.example.assertions.RebalanceAssertions.assertBuysAndSellsOffsetWithinRoundingTolerance;
import static org.example.assertions.RebalanceAssertions.assertOutputIsConsistentWith;

/**
 * Property-style checks that hold for every valid input, independent of the specific expected numbers:
 * completeness, no duplicates, action matches variance sign, HOLD means zero, and buys offset sells.
 */
public class OutputIntegrityTest extends BaseRebalancingTest {

    @Test(groups = {"regression", "positive"},
            dataProvider = "allScenarios",
            description = "Every input security appears exactly once with a consistent action and quantity")
    public void isOutputCompleteAndConsistent(Scenario scenario) {
        RebalanceResponse result = client().rebalance(scenario.request());
        assertOutputIsConsistentWith(scenario.request(), result);
    }

    @Test(groups = {"regression", "calculation"},
            dataProvider = "balancedScenarios",
            description = "When target and current both sum to the same total, BUY value equals SELL value within rounding tolerance")
    public void buysSecurityOffsetSells(Scenario scenario) {
        RebalanceResponse result = client().rebalance(scenario.request());
        assertBuysAndSellsOffsetWithinRoundingTolerance(scenario.request(), result);
    }
}
