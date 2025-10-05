package com.employee.modules.payment.service.PaymentStrategy;

import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.payment.dto.response.PaymentResult;
import com.employee.modules.payment.service.PaymentStrategy.PaymentStrategy;
import org.springframework.stereotype.Component;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Component
public class SyriatelCashPaymentStrategy implements PaymentStrategy {

    public SyriatelCashPaymentStrategy() {

    }

    @Override
    public boolean supports(String methodName) {


        return methodName != null
                && methodName.trim().equalsIgnoreCase("Syriatel Cash");
    }

    @Override
    public PaymentResult pay(PackageEntity packageEntity, double amount, Long clientId) {


        return new PaymentResult(true,packageEntity.getId(), null, getMessage(""));
    }
}