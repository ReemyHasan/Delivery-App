package com.qlc.modules.payment.event;

import com.qlc.modules.payment.service.TransactionService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InitTransactionEventHandler {
    private final TransactionService transactionService;

    public InitTransactionEventHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Transactional
    @EventListener
    public void handlePackageApproved(InitTransactionEvent event) {
        transactionService.createTransactionForPackage(event.getPkg());
    }
}
