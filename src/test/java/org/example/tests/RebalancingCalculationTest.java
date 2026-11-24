package org.example.tests;


import org.example.models.RebalanceResponse;
import org.example.test_models.Scenario;
import org.example.testdata.CalculationScenarios;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import static org.example.assertions.RebalanceAssertions.assertTradesMatch;

/**
 * BUY / SELL / HOLD and share-quantity calculations for typical portfolios.
 */
public class RebalancingCalculationTest extends BaseRebalancingTest {
    @Autowired
    private CalculationScenarios calculationScenarios;

    @Test(groups = {"smoke", "positive", "calculation"},
            description = "Assessment portfolio: BUY 67 IBM, SELL 45 ORCL, HOLD MSFT/AAPL/HD")
    public void requiresBuyIbmAndSellOrcl() {
        assertScenario(CalculationScenarios.ASSESSMENT);
    }

    @Test(groups = {"smoke", "positive", "calculation"},
            description = "Security below its target allocation is bought")
    public void isBoughtSecurityBelowTarget() {
        assertScenario(CalculationScenarios.BUY_WHOLE);
    }

    @Test(groups = {"smoke", "positive", "calculation"},
            description = "Security above its target allocation is sold")
    public void isSoldSecurityAboveTarget() {
        assertScenario(CalculationScenarios.SELL_WHOLE);
    }

    @Test(groups = {"smoke", "positive", "calculation"},
            description = "Security exactly at target is held with zero shares")
    public void isHeldSecurityAtTarget() {
        assertScenario(CalculationScenarios.HOLD_AT_TARGET);
    }

    @Test(groups = {"regression", "positive", "calculation"},
            dataProvider = "coreScenarios",
            description = "Action and share quantity for every core scenario (different prices, fractional shares)")
    public void producesExpectedTrades(Scenario scenario) {
        RebalanceResponse result = client().rebalance(scenario.request());
        assertTradesMatch(result, scenario.expected());
    }

    private void assertScenario(String scenarioName) {
        Scenario scenario = calculationScenarios.byName(scenarioName);
        assertTradesMatch(client().rebalance(scenario.request()), scenario.expected());
    }
}
