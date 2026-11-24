package org.example.tests;

import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.example.clients.RebalancingClient;
import org.example.models.SecurityInput;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Shared lifecycle. {@code alwaysRun = true} is required: without it TestNG skips these configuration
 * methods when a run is filtered to groups they do not belong to (e.g. smoke only).
 */
@Slf4j
@SpringBootTest
public abstract class BaseRebalancingTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private ObjectProvider<RebalancingClient> clientProvider;
    @Autowired
    public ScenarioDataProviders dataProviders;

    @Getter
    @Accessors(fluent = true)
    private RebalancingClient client;

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method, Object[] parameters) {
        client = clientProvider.getObject();

        log.info(
                "START {} {}",
                method.getName(),
                Arrays.toString(parameters)
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            log.info(
                    "END {} -> {}",
                    result.getMethod().getMethodName(),
                    statusName(result.getStatus())
            );
        } finally {
            if (client != null) {
                client.close();
                client = null;
            }
        }
    }

    private static String statusName(int status) {
        return switch (status) {
            case ITestResult.SUCCESS -> "PASS";
            case ITestResult.FAILURE -> "FAIL";
            case ITestResult.SKIP -> "SKIP";
            default -> "STATUS " + status;
        };
    }

    @DataProvider(name = "allScenarios")
    public Object[][] allScenarios() {
        return dataProviders.allScenarios();
    }

    @DataProvider(name = "balancedScenarios")
    public Object[][] balancedScenarios() {
        return dataProviders.balancedScenarios();
    }

    @DataProvider(name = "coreScenarios")
    public Object[][] coreScenarios() {
        return dataProviders.coreScenarios();
    }

    @DataProvider(name = "boundaryScenarios")
    public Object[][] boundaryScenarios() {
        return dataProviders.boundaryScenarios();
    }

    @DataProvider(name = "roundingScenarios")
    public Object[][] roundingScenarios() {
        return dataProviders.roundingScenarios();
    }

    @DataProvider(name = "invalidScenarios")
    public Object[][] invalidScenarios() {
        return dataProviders.invalidScenarios();
    }
}
