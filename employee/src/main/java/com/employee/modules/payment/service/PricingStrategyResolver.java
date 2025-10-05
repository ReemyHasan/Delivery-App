package com.employee.modules.payment.service;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PricingStrategyResolver {

    private final Map<String, PricingStrategy> strategies;

    public PricingStrategyResolver(Map<String, PricingStrategy> strategies) {
        this.strategies = strategies;
    }

    public PricingStrategy resolve(String strategyName) {
        PricingStrategy strategy = strategies.get(strategyName);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported pricing strategy: " + strategyName);
        }
        return strategy;
    }
}
