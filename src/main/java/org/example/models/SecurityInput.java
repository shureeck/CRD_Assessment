package org.example.models;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record SecurityInput(String security,
                            BigDecimal targetPercent,
                            BigDecimal currentPercent,
                            BigDecimal unitPrice) {
}
