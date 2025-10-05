package com.employee.modules.payment.service.PaymentStrategy;

import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.payment.dto.response.PaymentResult;

public interface PaymentStrategy {
    boolean supports(String methodName);  // For selecting the right handler
    PaymentResult pay(PackageEntity packageEntity, double amount, Long clientId);
}