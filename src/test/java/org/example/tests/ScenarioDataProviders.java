package org.example.tests;


import lombok.RequiredArgsConstructor;
import org.example.models.SecurityInput;
import org.example.testdata.CalculationScenarios;
import org.example.testdata.InvalidScenarios;
import org.springframework.stereotype.Component;
import org.testng.annotations.DataProvider;

import java.math.BigDecimal;
import java.util.List;

/**
 * TestNG DataProviders. Data lives in {@code testdata}; this class only adapts it to TestNG's Object[][] format.
 */
@Component
@RequiredArgsConstructor
public final class ScenarioDataProviders {
    private final CalculationScenarios calculationScenarios;
    private final InvalidScenarios invalidScenarios;

    public Object[][] coreScenarios() {
        return rows(calculationScenarios.core());
    }

    public Object[][] boundaryScenarios() {
        return rows(calculationScenarios.boundary());
    }

    public Object[][] roundingScenarios() {
        return rows(calculationScenarios.rounding());
    }

    public Object[][] allScenarios() {
        return rows(calculationScenarios.all());
    }

    /**
     * Only scenarios where the target and current percentages add up to the same total (the buy/sell offset invariant applies).
     */
    public Object[][] balancedScenarios() {
        return rows(calculationScenarios.all().stream()
                .filter(scenario -> {
                    BigDecimal targets = scenario.request().securities().stream()
                            .map(SecurityInput::targetPercent).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal currents = scenario.request().securities().stream()
                            .map(SecurityInput::currentPercent).reduce(BigDecimal.ZERO, BigDecimal::add);
                    return targets.compareTo(currents) == 0;
                })
                .toList());
    }

    public Object[][] invalidScenarios() {
        return rows(invalidScenarios.all());
    }

    private static Object[][] rows(List<?> items) {
        return items.stream().map(item -> new Object[]{item}).toArray(Object[][]::new);
    }
}
