package org.example.clients;

import org.example.models.RebalanceRequest;
import org.example.models.RebalanceResponse;

/**
 * <p>Every test talks to the system under test only through this interface. The assessment does not
 * supply an application, API or UI, so today the only implementation is
 * {@link org.example.adapters.ReferenceRebalancingAdapter} (a demonstration stand-in).
 * When a real interface exists, write a new implementation (REST Assured, Selenium/Playwright, ...)
 * and configuration for it in {@link org.example.config.RebalancingConfiguration}
 * and define appropriate configuration in {application.properties}; no test needs to change.
 *
 * <p>Contract: implementations throw {@link RebalancingRejectedException} when the system rejects the
 * input (e.g. an HTTP 400 or a UI validation message).
 */
public interface RebalancingClient extends AutoCloseable {
    RebalanceResponse rebalance(RebalanceRequest request);

    /**
     * Real adapters release HTTP clients / browser sessions here.
     */
    @Override
    default void close() {
        // nothing to release by default
    }
}

