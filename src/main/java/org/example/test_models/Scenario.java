package org.example.test_models;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.example.models.RebalanceRequest;

import java.util.Map;

/**
 * A valid input together with the independently specified expected trades (keyed by security symbol).
 */

@Getter
@Accessors(fluent = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Scenario extends BaseScenario {
    Map<String, ExpectedTrade> expected;

    public Scenario(
            String name,
            RebalanceRequest request,
            Map<String, ExpectedTrade> expected
    ) {
        super(name, request);
        this.expected = Map.copyOf(expected);
    }
}
