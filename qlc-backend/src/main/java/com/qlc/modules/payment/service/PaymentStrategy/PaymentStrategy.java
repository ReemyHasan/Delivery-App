package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.modules.payment.dto.response.PaymentResult;

public interface PaymentStrategy {
    boolean supports(String methodName);  // For selecting the right handler
    PaymentResult pay(Long pkgId, double amount, Long clientId);
}