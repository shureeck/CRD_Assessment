package org.example.tests;

import org.example.test_models.InvalidScenario;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import static org.example.assertions.RebalanceAssertions.assertRejected;

/**
 * Invalid input handling. The assessment does not specify this behaviour, so these tests encode the
 * ASSUMPTION that invalid input is rejected with an error naming the field. They carry the
 * "assumption" group so they can be excluded or re-baselined once the product owner answers.
 */
public class RebalancingNegativeTest extends BaseRebalancingTest {

    @Test(groups = {"regression", "negative", "assumption"},
            dataProvider = "invalidScenarios",
            description = "Invalid input is rejected and the offending field is identified (ASSUMED behaviour)")
    public void isRejectedInvalidInput(@Autowired InvalidScenario scenario) {
        assertRejected(client(), scenario.request(), scenario.offendingField());
    }
}
