package org.example.config;

import org.example.adapters.ReferenceRebalancingAdapter;
import org.example.clients.RebalancingClient;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class RebalancingConfiguration {
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    @ConditionalOnProperty(
            name = "rebalancing.client",
            havingValue = "reference",
            matchIfMissing = true
    )
    RebalancingClient referenceClient() {
        return new ReferenceRebalancingAdapter();
    }
}
