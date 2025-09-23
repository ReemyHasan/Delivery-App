package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.modules.payment.dto.response.PaymentResult;

public class SyriatelCashPaymentStrategy implements PaymentStrategy {

    public SyriatelCashPaymentStrategy() {

    }

    @Override
    public boolean supports(String methodName) {
        return "Syriatel Cash".equalsIgnoreCase(methodName);
    }

    @Override
    public PaymentResult pay(Long pkgId, double amount, Long clientId) {


        return new PaymentResult(true, pkgId, null);
    }
}