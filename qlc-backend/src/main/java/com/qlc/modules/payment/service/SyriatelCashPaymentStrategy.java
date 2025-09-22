package com.qlc.modules.payment.service;

import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.payment.repository.PaymentMethodRepository;
import org.springframework.stereotype.Component;

@Component
public class SyriatelCashPaymentStrategy implements PaymentStrategy {
    private final PaymentMethodRepository paymentMethodRepository;

    public SyriatelCashPaymentStrategy(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @Override
    public PaymentResult processPayment(PaymentRequest request) {
        return new PaymentResult(true, request.getPackageId(), null);
    }

    @Override
    public PaymentMethod getPaymentMethod() {
        return paymentMethodRepository.findByNameEn("Syriatel Cash").orElse(null);
    }
}
