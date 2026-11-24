package org.example.test_models;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.example.models.RebalanceRequest;

/**
 * An invalid input and the input field that an input-validating system is expected to reject (ASSUMPTION).
 */
@Getter
@Accessors(fluent = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvalidScenario extends BaseScenario {
    String offendingField;

    public InvalidScenario(String name, RebalanceRequest rebalanceRequest, String offendingField) {
        super(name, rebalanceRequest);
        this.offendingField = offendingField;
    }
}
