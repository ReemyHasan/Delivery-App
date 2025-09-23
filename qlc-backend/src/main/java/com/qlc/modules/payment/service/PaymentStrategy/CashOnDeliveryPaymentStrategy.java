package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.modules.payment.dto.response.PaymentResult;

public class CashOnDeliveryPaymentStrategy implements PaymentStrategy {

    public CashOnDeliveryPaymentStrategy() {

    }

    @Override
    public boolean supports(String methodName) {
        return "Cash on Delivery".equalsIgnoreCase(methodName);
    }

    @Override
    public PaymentResult pay(Long pkgId, double amount, Long clientId) {


        return new PaymentResult(true, pkgId, null);
    }
}