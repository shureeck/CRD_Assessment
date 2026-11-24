package org.example.test_models;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.models.RebalanceRequest;
import org.example.models.SecurityInput;

import java.math.BigDecimal;
import java.util.List;

/**
 * Small builders so test data reads like the assessment table: symbol, target %, current %, unit price.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecuritiesFixtures {
    /**
     * Strings (not doubles) are used so decimal values like 19.99 are represented exactly.
     */
    public static SecurityInput createSecurity(String security, String target, String current, String price) {
        return new SecurityInput(security, createBigDecimal(target), createBigDecimal(current), createBigDecimal(price));
    }

    public static RebalanceRequest createRebalanceRequest(String account, String totalAssets, SecurityInput... securities) {
        return new RebalanceRequest(account, createBigDecimal(totalAssets), List.of(securities));
    }

    private static BigDecimal createBigDecimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
