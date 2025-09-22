package com.qlc.modules.packet.event;

import com.qlc.modules.packet.service.PackageService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaymentEventHandler {

    private final PackageService packageService;

    public PaymentEventHandler(PackageService packageService) {
        this.packageService = packageService;
    }

    @Transactional
    @EventListener
    public void handlePaymentProcessed(PaymentProcessedEvent event) {
        packageService.markPackageAsPaid(event.getPackageId());
        // To be added
//        transactionService.save()
    }
}
