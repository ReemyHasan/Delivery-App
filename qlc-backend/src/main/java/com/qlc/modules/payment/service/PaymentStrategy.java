package com.qlc.modules.payment.service;

import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.model.PaymentMethod;

import java.math.BigDecimal;

public interface PaymentStrategy {
    PaymentResult processPayment(PaymentRequest request);
//    PaymentResult refundPayment();
    PaymentMethod getPaymentMethod();
}
