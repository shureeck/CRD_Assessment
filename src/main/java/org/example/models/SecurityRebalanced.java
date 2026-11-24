package org.example.models;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record SecurityRebalanced(Action action,
                                 BigDecimal sharesToBuy,
                                 BigDecimal targetVariance,
                                 String security,
                                 BigDecimal targetPercent,
                                 BigDecimal currentPercent,
                                 BigDecimal unitPrice) {
}
