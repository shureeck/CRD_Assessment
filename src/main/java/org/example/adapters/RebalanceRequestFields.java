package org.example.adapters;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum RebalanceRequestFields {
    TOTAL_ASSET("totalAsset"),
    SECURITIES("securities"),
    SECURITY("security"),
    CURRENT_PERCENT("currentPercent"),
    UNIT_PRICE("unitPrice"),
    TARGET_PERCENT("targetPercent");

    String field;
}
