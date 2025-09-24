package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.dto.response.PaymentResult;

import static com.qlc.general.utils.PublicFunctions.getMessage;

public class SyriatelCashPaymentStrategy implements PaymentStrategy {

    public SyriatelCashPaymentStrategy() {

    }

    @Override
    public boolean supports(String methodName) {
        return "Syriatel Cash".equalsIgnoreCase(methodName);
    }

    @Override
    public PaymentResult pay(PackageEntity packageEntity, double amount, Long clientId) {


        return new PaymentResult(true,packageEntity.getId(), null, getMessage(""));
    }
}