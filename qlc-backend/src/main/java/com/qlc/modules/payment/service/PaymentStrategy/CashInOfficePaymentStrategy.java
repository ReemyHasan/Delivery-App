package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.modules.payment.dto.response.PaymentResult;

public class CashInOfficePaymentStrategy implements PaymentStrategy {

    public CashInOfficePaymentStrategy() {

    }

    @Override
    public boolean supports(String methodName) {
        return "Cash in Office".equalsIgnoreCase(methodName);
    }

    @Override
    public PaymentResult pay(Long pkgId, double amount, Long clientId) {


        return new PaymentResult(true,pkgId, null);
    }
}
