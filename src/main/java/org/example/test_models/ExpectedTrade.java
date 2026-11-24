package org.example.test_models;

import org.example.models.Action;

import java.math.BigDecimal;

import static org.example.models.Action.BUY;
import static org.example.models.Action.SELL;
import static org.example.models.Action.HOLD;

/**
 * Expected outcome for one security. Values are hand-calculated literals, never computed by the code under test.
 */
public record ExpectedTrade(Action action, BigDecimal targetVariance, BigDecimal shares) {

    public static ExpectedTrade buy(String targetVariance, String shares) {
        return new ExpectedTrade(BUY, new BigDecimal(targetVariance), new BigDecimal(shares));
    }

    public static ExpectedTrade sell(String targetVariance, String shares) {
        return new ExpectedTrade(SELL, new BigDecimal(targetVariance), new BigDecimal(shares));
    }

    public static ExpectedTrade hold() {
        return new ExpectedTrade(HOLD, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public static ExpectedTrade hold(String targetVariance) {
        return new ExpectedTrade(HOLD, new BigDecimal(targetVariance), BigDecimal.ZERO);
    }
}
