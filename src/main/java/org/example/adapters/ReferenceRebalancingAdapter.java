package org.example.adapters;

import org.example.clients.RebalancingClient;
import org.example.clients.RebalancingRejectedException;
import org.example.models.RebalanceRequest;
import org.example.models.RebalanceResponse;
import org.example.models.SecurityRebalanced;
import org.example.models.Action;
import org.example.models.SecurityInput;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.example.adapters.RebalanceRequestFields.CURRENT_PERCENT;
import static org.example.adapters.RebalanceRequestFields.SECURITIES;
import static org.example.adapters.RebalanceRequestFields.SECURITY;
import static org.example.adapters.RebalanceRequestFields.TARGET_PERCENT;
import static org.example.adapters.RebalanceRequestFields.TOTAL_ASSET;
import static org.example.adapters.RebalanceRequestFields.UNIT_PRICE;
import static org.example.clients.RebalancingRejectedException.AT_LEAST_ONE_MSG;
import static org.example.clients.RebalancingRejectedException.DUPLICATE_SECURITY_MSG;
import static org.example.clients.RebalancingRejectedException.GREATER_ZERO_MSG;
import static org.example.clients.RebalancingRejectedException.NOT_BLANK_MSG;
import static org.example.clients.RebalancingRejectedException.PRESENT_NOT_NEGATIVE_MSG;
import static org.example.models.Action.HOLD;
import static org.example.models.Action.BUY;
import static org.example.models.Action.SELL;

/**
 * REFERENCE IMPLEMENTATION - NOT THE SYSTEM UNDER TEST.
 *
 * <p>The assessment provides no application, so this small stand-in exists only so the framework can
 * be executed end to end in an interview. It is NOT the employer's application and passing tests
 * against it proves nothing about the real product. It encodes the ASSUMPTIONS in
 * docs/assumptions-and-open-questions.md (4 decimal places, HALF_UP, fractional shares, input
 * validation rules). Expected values in the tests are literals and never come from this class.
 *
 * <p>Formula:
 * <pre>
 *   variance    = current% - target%
 *   tradeAmount = totalAssets * |variance| / 100
 *   shares      = tradeAmount / unitPrice   (rounded once, at the end)
 * </pre>
 */

public final class ReferenceRebalancingAdapter implements RebalancingClient {

    private static final int SHARE_SCALE = 0;
    private static final RoundingMode SHARE_ROUNDING = RoundingMode.HALF_UP;

    @Override
    public RebalanceResponse rebalance(RebalanceRequest request) {
        validate(request);
        List<SecurityRebalanced> trades = request.securities().stream()
                .map(securityInput -> calculateTrade(request.totalAsset(), securityInput))
                .toList();
        return new RebalanceResponse(request.account(), trades);
    }

    private SecurityRebalanced calculateTrade(BigDecimal totalAssets, SecurityInput input) {
        BigDecimal variance = input.currentPercent().subtract(input.targetPercent());
        // movePointLeft(2) is an exact division by 100, so rounding happens only once, below.
        BigDecimal tradeAmount = totalAssets.multiply(variance.abs()).movePointLeft(2);
        BigDecimal shares = tradeAmount.divide(input.unitPrice(), SHARE_SCALE, SHARE_ROUNDING);
        Action action = determineAction(variance, shares);
        return SecurityRebalanced.builder()
                .security(input.security())
                .targetPercent(input.targetPercent())
                .currentPercent(input.currentPercent())
                .unitPrice(input.unitPrice())
                .action(action)
                .sharesToBuy(shares)
                .targetVariance(variance)
                .build();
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

    private static void validate(RebalanceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        validateTotalAssets(request.totalAsset());
        validateSecurities(request.securities());
    }

    private static void validateTotalAssets(BigDecimal totalAssets) {
        if (totalAssets == null || totalAssets.signum() <= 0) {
            throw new RebalancingRejectedException(
                    TOTAL_ASSET, GREATER_ZERO_MSG
            );
        }
    }

    private static void validateSecurities(List<SecurityInput> securities) {
        if (securities == null || securities.isEmpty()) {
            throw new RebalancingRejectedException(
                    SECURITIES, AT_LEAST_ONE_MSG
            );
        }
        Set<String> seen = new HashSet<>();
        for (SecurityInput input : securities) {
            validateSecurity(input, seen);
        }
    }

    private static void validateSecurity(
            SecurityInput input,
            Set<String> seen
    ) {
        String security = input.security();
        if (security == null || security.isBlank()) {
            throw new RebalancingRejectedException(SECURITY, NOT_BLANK_MSG);
        }
        if (!seen.add(security)) {
            throw new RebalancingRejectedException(SECURITIES, DUPLICATE_SECURITY_MSG + security);
        }
        validateNonNegative(input.targetPercent(), TARGET_PERCENT);
        validateNonNegative(input.currentPercent(), CURRENT_PERCENT);

        if (input.unitPrice() == null ||
                input.unitPrice().signum() <= 0) {
            throw new RebalancingRejectedException(
                    UNIT_PRICE, GREATER_ZERO_MSG
            );
        }
    }

    private static void validateNonNegative(BigDecimal value, RebalanceRequestFields field) {
        if (value == null || value.signum() < 0) {
            throw new RebalancingRejectedException(field, PRESENT_NOT_NEGATIVE_MSG);
        }
    }
}
