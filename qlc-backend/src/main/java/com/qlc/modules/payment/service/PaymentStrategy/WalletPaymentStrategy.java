package com.qlc.modules.payment.service.PaymentStrategy;

import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.dto.response.PaymentResult;
import org.springframework.stereotype.Component;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class WalletPaymentStrategy implements PaymentStrategy {

    public WalletPaymentStrategy() {

    }

    @Override
    public boolean supports(String methodName) {

        return methodName != null
                && methodName.trim().equalsIgnoreCase("Wallet");
    }

    @Override
    public PaymentResult pay(PackageEntity packageEntity, double amount, Long clientId) {


        return new PaymentResult(true,packageEntity.getId(), null, getMessage(""));
    }
}