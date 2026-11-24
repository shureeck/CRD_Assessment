package org.example.models;

import java.math.BigDecimal;
import java.util.List;

public record RebalanceRequest(String account, BigDecimal totalAsset, List<SecurityInput> securities) {
}
