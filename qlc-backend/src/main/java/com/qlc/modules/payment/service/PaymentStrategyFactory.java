package com.qlc.modules.payment.service;

import com.qlc.general.exception.CustomException;
import com.qlc.modules.payment.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class PaymentStrategyFactory {

    private final Map<PaymentMethod, PaymentStrategy> strategies;

    public PaymentStrategyFactory(List<PaymentStrategy> paymentStrategies) {
        this.strategies = paymentStrategies.stream()
                .filter(Objects::nonNull) // skip null strategies
                .filter(ps -> ps.getPaymentMethod() != null)
                .collect(Collectors.toMap(
                        PaymentStrategy::getPaymentMethod,
                        Function.identity()
                ));
    }

    public PaymentStrategy getStrategy(PaymentMethod paymentMethod) {
        PaymentStrategy strategy = strategies.get(paymentMethod);
        if (strategy == null) {
            throw new CustomException(getMessage("payment_method_not_exist"));
        }
        return strategy;
    }

    public boolean isPaymentMethodSupported(PaymentMethod method) {
        return strategies.containsKey(method);
    }
}