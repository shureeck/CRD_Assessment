package org.example.tests;

import org.example.test_models.Scenario;
import org.testng.annotations.Test;

import static org.example.assertions.RebalanceAssertions.assertTradesMatch;


/**
 * Edge values (0%, 100%, tiny variance, huge price) and rounding behaviour at the 5th decimal place.
 */
public class RebalancingBoundaryTest extends BaseRebalancingTest {

    @Test(groups = {"regression", "boundary", "calculation"},
            dataProvider = "boundaryScenarios",
            description = "Allocation, price and variance edge values")
    public void producesExpectedTrades(Scenario scenario) {
        assertTradesMatch(client().rebalance(scenario.request()), scenario.expected());
    }

    @Test(groups = {"regression", "boundary", "calculation"},
            dataProvider = "roundingScenarios",
            description = "Quantities are rounded to 4 decimal places using HALF_UP (ASSUMPTION - see docs)")
    public void roundsHalfUpToFourDecimals(Scenario scenario) {
        assertTradesMatch(client().rebalance(scenario.request()), scenario.expected());
    }
}
