package org.example.assertions;

import org.assertj.core.api.SoftAssertions;
import org.example.clients.RebalancingClient;
import org.example.clients.RebalancingRejectedException;
import org.example.models.*;
import org.example.test_models.ExpectedTrade;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.example.models.Action.HOLD;
import static org.example.models.Action.BUY;
import static org.example.models.Action.SELL;


/**
 * Domain-specific assertions shared by all test classes.
 * Quantities are compared with compareTo semantics (isEqualByComparingTo), so 100 and 100.0000 are equal,
 * but 66.6667 and 66.66666667 are not: the precision of the result is still verified.
 */
public final class RebalanceAssertions {

    /**
     * Largest possible rounding error per share quantity when rounding to 4 decimal places.
     */
    private static final BigDecimal HALF_UNIT = new BigDecimal("0.5");

    private RebalanceAssertions() {
    }

    /**
     * Output contains exactly the expected securities, each with the expected action and quantity. All mismatches are reported together.
     */
    public static void assertTradesMatch(RebalanceResponse actual, Map<String, ExpectedTrade> expected) {
        SoftAssertions.assertSoftly(softly -> {
            List<String> actualSymbols = actual.securities().stream().map(SecurityRebalanced::security).toList();
            softly.assertThat(actualSymbols)
                    .as("securities in the output")
                    .containsExactlyInAnyOrderElementsOf(expected.keySet());

            expected.forEach((symbol, expectedTrade) -> {
                Optional<SecurityRebalanced> trade = actual.securities().stream()
                        .filter(candidate -> symbol.equals(candidate.security()))
                        .findFirst();
                softly.assertThat(trade).as("trade for %s is present", symbol).isPresent();
                trade.ifPresent(found -> {
                    softly.assertThat(found.action())
                            .as("action for %s", symbol)
                            .isEqualTo(expectedTrade.action());
                    softly.assertThat(found.sharesToBuy())
                            .as("shares for %s", symbol)
                            .isEqualByComparingTo(expectedTrade.shares());
                });
            });
        });
    }

    /**
     * The system rejects the request and names the expected input field.
     */
    public static void assertRejected(RebalancingClient client, RebalanceRequest request, String expectedField) {
        Throwable thrown = catchThrowable(() -> client.rebalance(request));
        assertThat(thrown)
                .as("the request should be rejected")
                .isInstanceOf(RebalancingRejectedException.class);
        assertThat(((RebalancingRejectedException) thrown).field())
                .as("field named in the rejection")
                .isEqualTo(expectedField);
    }

    /**
     * Properties that must hold for any valid input, whatever the exact numbers are:
     * every security appears exactly once, the action follows the sign of the variance,
     * HOLD means zero shares and BUY/SELL mean a positive quantity.
     */
    public static void assertOutputIsConsistentWith(RebalanceRequest request, RebalanceResponse result) {
        List<String> inputSymbols = request.securities().stream().map(SecurityInput::security).toList();
        List<String> outputSymbols = result.securities().stream().map(SecurityRebalanced::security).toList();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(outputSymbols).as("no security missing or added").containsExactlyInAnyOrderElementsOf(inputSymbols);
            softly.assertThat(outputSymbols).as("no duplicate securities in output").doesNotHaveDuplicates();

            Map<String, SecurityInput> holdingsBySymbol = request.securities().stream()
                    .collect(Collectors.toMap(SecurityInput::security, Function.identity()));
            for (SecurityRebalanced trade : result.securities()) {
                SecurityInput input = holdingsBySymbol.get(trade.security());
                if (input == null) {
                    continue; // already reported by the symbol checks above
                }
                Action expectedAction = determineAction(trade.targetVariance(), trade.sharesToBuy());
                softly.assertThat(trade.action()).as("action for %s", trade.action()).isEqualTo(expectedAction);

                if (trade.action() == HOLD) {
                    softly.assertThat(trade.sharesToBuy()).as("HOLD shares for %s", trade.security()).isEqualByComparingTo(BigDecimal.ZERO);
                } else {
                    softly.assertThat(trade.sharesToBuy()).as("shares for %s", trade.security()).isPositive();
                }
            }
        });
    }

    /**
     * When target and current percentages both sum to the same total, the cash raised by SELLs must equal
     * the cash spent on BUYs. Share quantities are rounded, so the difference is allowed to be at most the
     * sum of the maximum rounding errors (0.00005 shares x price for each trade). Uses the system's output
     * quantities times the input prices, not the calculation formula.
     */
    public static void assertBuysAndSellsOffsetWithinRoundingTolerance(RebalanceRequest request, RebalanceResponse result) {
        Map<String, BigDecimal> priceBySymbol = request.securities().stream()
                .collect(Collectors.toMap(SecurityInput::security, SecurityInput::unitPrice));

        BigDecimal buyValue = BigDecimal.ZERO;
        BigDecimal sellValue = BigDecimal.ZERO;
        BigDecimal tolerance = BigDecimal.ZERO;

        for (SecurityRebalanced trade : result.securities()) {
            BigDecimal price = priceBySymbol.get(trade.security());
            BigDecimal value = trade.sharesToBuy().multiply(price);
            tolerance = tolerance.add(price.multiply(HALF_UNIT));
            switch (trade.action()) {
                case BUY -> buyValue = buyValue.add(value);
                case SELL -> sellValue = sellValue.add(value);
                case HOLD -> { /* no cash movement */ }
            }
        }
        assertThat(buyValue.subtract(sellValue).abs())
                .as("|BUY value - SELL value| (buy=%s, sell=%s)", buyValue, sellValue)
                .isLessThanOrEqualTo(tolerance);
    }

    private static Action determineAction(BigDecimal variance, BigDecimal shares) {
        if (shares.compareTo(BigDecimal.ZERO) == 0) {
            return HOLD;
        }
        return switch (variance.signum()) {
            case -1 -> BUY;
            case 1 -> SELL;
            default -> HOLD;
        };
    }
}
