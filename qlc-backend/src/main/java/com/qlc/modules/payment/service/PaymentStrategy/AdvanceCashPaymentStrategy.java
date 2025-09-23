package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.general.enums.TransactionStatus;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.model.Transaction;

public class AdvanceCashPaymentStrategy implements PaymentStrategy {

    public AdvanceCashPaymentStrategy() {

    }

    @Override
    public boolean supports(String methodName) {
        return "Advance Cash".equalsIgnoreCase(methodName);
    }

    @Override
    public PaymentResult pay(Long pkgId, double amount, Long clientId) {


        return new PaymentResult(true,pkgId, null);
    }
}
