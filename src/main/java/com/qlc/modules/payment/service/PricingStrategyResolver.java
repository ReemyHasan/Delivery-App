package com.qlc.modules.payment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PricingStrategyResolver {

    private final Map<String, PricingStrategy> strategies;

    public PricingStrategy resolve(String strategyName) {
        PricingStrategy strategy = strategies.get(strategyName);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported pricing strategy: " + strategyName);
        }
        return strategy;
    }
}
