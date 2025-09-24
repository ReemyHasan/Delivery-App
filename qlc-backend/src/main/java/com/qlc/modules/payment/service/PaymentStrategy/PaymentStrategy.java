package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.dto.response.PaymentResult;

public interface PaymentStrategy {
    boolean supports(String methodName);  // For selecting the right handler
    PaymentResult pay(PackageEntity packageEntity, double amount, Long clientId);
}