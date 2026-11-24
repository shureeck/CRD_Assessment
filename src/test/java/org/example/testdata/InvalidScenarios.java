package org.example.testdata;

import lombok.RequiredArgsConstructor;
import org.example.config.TestProperties;
import org.example.models.RebalanceRequest;
import org.example.models.SecurityInput;
import org.example.test_models.InvalidScenario;
import org.example.test_models.SecuritiesFixtures;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

import static org.example.adapters.RebalanceRequestFields.CURRENT_PERCENT;
import static org.example.adapters.RebalanceRequestFields.SECURITIES;
import static org.example.adapters.RebalanceRequestFields.SECURITY;
import static org.example.adapters.RebalanceRequestFields.TARGET_PERCENT;
import static org.example.adapters.RebalanceRequestFields.TOTAL_ASSET;
import static org.example.adapters.RebalanceRequestFields.UNIT_PRICE;
import static org.example.test_models.SecuritiesFixtures.createSecurity;

/**
 * Invalid inputs. The assessment does not define behaviour for these, so "the system rejects the
 * input and identifies the field" is an ASSUMPTION (see docs/assumptions-and-open-questions.md).
 * Each scenario contains exactly one defect so a failure points at one rule.
 */
@Component
@RequiredArgsConstructor
public final class InvalidScenarios {

    private static final SecurityInput VALID = createSecurity("IBM", "20", "10", "150");
    private final TestProperties properties;

    public List<InvalidScenario> all() {
        return List.of(
                new InvalidScenario("Zero total assets",
                        createRebalanceRequest("0", VALID), TOTAL_ASSET.getField()),
                new InvalidScenario("Negative total assets",
                        createRebalanceRequest("-100000", VALID), TOTAL_ASSET.getField()),
                new InvalidScenario("Missing total assets",
                        createRebalanceRequest(null, VALID), TOTAL_ASSET.getField()),

                new InvalidScenario("Zero unit price",
                        createRebalanceRequest("100000", createSecurity("IBM", "20", "10", "0")),
                        UNIT_PRICE.getField()),
                new InvalidScenario("Negative unit price",
                        createRebalanceRequest("100000", createSecurity("IBM", "20", "10", "-150")),
                        UNIT_PRICE.getField()),
                new InvalidScenario("Missing unit price",
                        createRebalanceRequest("100000", createSecurity("IBM", "20", "10", null)),
                        UNIT_PRICE.getField()),

                new InvalidScenario("Negative target percentage",
                        createRebalanceRequest("100000", createSecurity("IBM", "-20", "10", "150")),
                        TARGET_PERCENT.getField()),
                new InvalidScenario("Negative current percentage",
                        createRebalanceRequest("100000", createSecurity("IBM", "20", "-10", "150")),
                        CURRENT_PERCENT.getField()),
                new InvalidScenario("Missing target percentage",
                        createRebalanceRequest("100000", createSecurity("IBM", null, "10", "150")),
                        TARGET_PERCENT.getField()),
                new InvalidScenario("Missing current percentage",
                        createRebalanceRequest("100000", createSecurity("IBM", "20", null, "150")),
                        CURRENT_PERCENT.getField()),

                new InvalidScenario("Missing security symbol",
                        createRebalanceRequest("100000", createSecurity(null, "20", "10", "150")),
                        SECURITY.getField()),
                new InvalidScenario("Blank security symbol",
                        createRebalanceRequest("100000", createSecurity(" ", "20", "10", "150")),
                        SECURITY.getField()),
                new InvalidScenario("Duplicate security",
                        createRebalanceRequest("100000", createSecurity("IBM", "20", "10", "150"),
                                createSecurity("IBM", "20", "30", "150")),
                        SECURITIES.getField()),

                new InvalidScenario("Empty createRebalanceRequest", new RebalanceRequest(properties.account(), new BigDecimal("100000"), List.of()),
                        SECURITIES.getField()),
                new InvalidScenario("Missing createRebalanceRequest (null createSecuritys)",
                        createRebalanceRequest("100000"),
                        SECURITIES.getField()));
    }

    private RebalanceRequest createRebalanceRequest(
            @Nullable String totalAssets,
            SecurityInput... securities
    ) {
        return SecuritiesFixtures.createRebalanceRequest(
                properties.account(),
                totalAssets,
                securities
        );
    }
}
