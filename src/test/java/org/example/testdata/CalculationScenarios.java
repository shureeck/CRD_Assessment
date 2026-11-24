package org.example.testdata;

import lombok.RequiredArgsConstructor;
import org.example.config.TestProperties;
import org.example.models.RebalanceRequest;
import org.example.models.SecurityInput;
import org.example.test_models.ExpectedTrade;
import org.example.test_models.Scenario;
import org.example.test_models.SecuritiesFixtures;
import org.example.test_models.SecurityCase;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.example.test_models.ExpectedTrade.*;
import static org.example.test_models.SecuritiesFixtures.createSecurity;


/**
 * Valid-input scenarios. Expected quantities are hand-calculated under the documented assumptions
 * (fractional shares, 4 decimal places, HALF_UP) and cross-checked independently; see
 * docs/assumptions-and-open-questions.md. Working for each: shares = total * |variance| / 100 / price.
 */
@Component
@RequiredArgsConstructor
public final class CalculationScenarios {
    private final TestProperties properties;

    public static final String ASSESSMENT = "Assessment portfolio (ABC, $100,000)";
    public static final String BUY_WHOLE = "BUY: whole shares";
    public static final String SELL_WHOLE = "SELL: whole shares";
    public static final String HOLD_AT_TARGET = "HOLD: exactly at target";

    /**
     * Core calculation scenarios: BUY, SELL, HOLD and different unit prices.
     */
    public List<Scenario> core() {
        return List.of(
                // IBM: 10,000 / 150 = 66.6666... ORCL: 10,000 / 220 = 45.4545... Other securities have zero variance.
                scenario(ASSESSMENT,
                        "100000",
                        securityCase("IBM", "20", "10", "150", buy("-10", "67")),
                        securityCase("MSFT", "20", "20", "90", hold()),
                        securityCase("ORCL", "20", "30", "220", sell("10", "45")),
                        securityCase("AAPL", "20", "20", "450", hold()),
                        securityCase("HD", "20", "20", "70", hold())),
                // 10% of 100,000 = 10,000 / 100 = 100
                scenario(BUY_WHOLE,
                        "100000",
                        securityCase("ACME", "25", "15", "100", buy("-10", "100"))),
                scenario(SELL_WHOLE,
                        "100000",
                        securityCase("ACME", "15", "25", "100", sell("10", "100"))),
                scenario(HOLD_AT_TARGET,
                        "100000",
                        securityCase("ACME", "20", "20", "100", hold())),
                // Total 200,000: A: 10% = 20,000 / 80 = 250 B: 5% = 10,000 / 60 = 166.6666... C: 5% = 10,000 / 12.50 = 800
                scenario("Different unit prices, balanced securities",
                        "200000",
                        securityCase("A", "40", "30", "80", buy("-10", "250")),
                        securityCase("B", "30", "35", "60", sell("5", "167")),
                        securityCase("C", "30", "35", "12.50", sell("5", "800"))),
                // 2.5% of 250,000 = 6,250 / 33 = 189.393939...
                scenario("Fractional BUY",
                        "250000",
                        securityCase("X", "12.5", "10", "33", buy("-2.5", "189"))),
                // 2.5% of 80,000 = 2,000 / 45.5 = 43.956043...
                scenario("Fractional SELL",
                        "80000",
                        securityCase("Y", "5", "7.5", "45.5", sell("2.5", "44"))));
    }

    /**
     * Edge values of allocation, price and variance.
     */
    public List<Scenario> boundary() {
        return List.of(
                // 20% of 100,000 = 20,000 / 200 = 100
                scenario("Zero current allocation",
                        "100000",
                        securityCase("Z", "20", "0", "200", buy("-20", "100"))),
                scenario("Zero target allocation",
                        "100000",
                        securityCase("Z", "0", "20", "200", sell("20", "100"))),
                // 100% of 100,000 / 400 = 250
                scenario("Target 100%, nothing held",
                        "100000",
                        securityCase("Z", "100", "0", "400", buy("-100", "250"))),
                scenario("Target 100%, fully held",
                        "100000",
                        securityCase("Z", "100", "100", "400", hold())),
                // 1% of 100,000 = 1,000 / 600,000 = 0.001666...
                scenario("High unit price gives a very small quantity",
                        "100000",
                        securityCase("BRK", "1", "0", "600000", hold("-1"))),
                // Variance -0.01 -> 10 / 150 = 0.066666...
                scenario("Very small negative variance (-0.01)",
                        "100000",
                        securityCase("T", "20", "19.99", "150", hold("-0.01"))),

                // Variance +0.01 -> 10 / 220 = 0.045454...
                scenario("Very small positive variance (+0.01)",
                        "100000",
                        securityCase("T", "20", "20.01", "220", hold("0.01"))));
    }


    /**
     * Rounding at the 5th decimal place. 1% of the total is divided by price 100, so the raw quantity is
     * total/10,000 and the tie cases are exact (12.34565 is NOT subject to floating-point error).
     * HALF_UP and HALF_EVEN differ on the tie cases, so they detect a different rounding mode.
     */

    public List<Scenario> rounding() {
        return List.of(scenario(
                        "Rounding: 12.34564 rounds down",
                        "123456.4",
                        securityCase("R", "1", "0", "100", buy("-1", "12"))),
                scenario("Rounding: 12.34565 tie rounds up (HALF_UP)",
                        "123456.5",
                        securityCase("R", "1", "0", "100", buy("-1", "12"))),
                scenario("Rounding: 12.34566 rounds up",
                        "123456.6",
                        securityCase("R", "1", "0", "100", buy("-1", "12"))),
                scenario("Rounding: SELL tie rounds the same as BUY",
                        "123456.5",
                        securityCase("R", "0", "1", "100", sell("1", "12"))),
                // 100 * 1% / 20,000 = 0.00005 -> 0.0001 (HALF_UP)
                scenario("Rounding: 0.00005 tie at the smallest unit",
                        "100",
                        securityCase("R", "1", "0", "20000", hold("-1"))));
    }

    public List<Scenario> all() {
        return Stream.of(core(), boundary(), rounding())
                .flatMap(List::stream)
                .toList();
    }

    public Scenario byName(String name) {
        return all().stream()
                .filter(scenario -> scenario.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No scenario named: " + name));
    }

    private RebalanceRequest createRebalanceRequest(
            String totalAssets,
            SecurityInput... securities
    ) {
        return SecuritiesFixtures.createRebalanceRequest(
                properties.account(),
                totalAssets,
                securities
        );
    }

    private SecurityCase securityCase(
            String security,
            String target,
            String current,
            String price,
            ExpectedTrade expected
    ) {
        return new SecurityCase(
                createSecurity(security, target, current, price),
                expected
        );
    }

    private Scenario scenario(
            String name,
            String totalAssets,
            SecurityCase... cases
    ) {
        List<SecurityInput> securities = Arrays.stream(cases)
                .map(SecurityCase::input)
                .toList();

        Map<String, ExpectedTrade> expected = Arrays.stream(cases)
                .collect(Collectors.toMap(
                        c -> c.input().security(),
                        SecurityCase::expected
                ));

        return new Scenario(
                name,
                createRebalanceRequest(totalAssets, securities.toArray(SecurityInput[]::new)),
                expected
        );
    }
}
