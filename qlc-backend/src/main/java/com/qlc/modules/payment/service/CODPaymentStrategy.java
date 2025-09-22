package com.qlc.modules.payment.service;

import com.qlc.general.enums.PaymentStatus;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.payment.repository.PaymentMethodRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CODPaymentStrategy implements PaymentStrategy {
    private final PaymentMethodRepository paymentMethodRepository;

    public CODPaymentStrategy(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @Override
    public PaymentResult processPayment(PaymentRequest request) {
        return new PaymentResult(true, request.getPackageId(), null);
    }

//    @Override
//    public PaymentResult refundPayment(String transactionId, BigDecimal amount) {
//        return null;
//    }

    @Override
    public PaymentMethod getPaymentMethod() {
        return paymentMethodRepository.findByNameEn("Cash on Delivery").orElse(null);
    }
}
