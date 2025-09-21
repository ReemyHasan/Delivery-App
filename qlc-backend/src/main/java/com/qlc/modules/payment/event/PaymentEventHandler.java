package com.qlc.modules.payment.event;

import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.service.PaymentService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaymentEventHandler {

//    private final PaymentService paymentService;
//
//    public PaymentEventHandler(PaymentService paymentService) {
//        this.paymentService = paymentService;
//    }
//
//    @Transactional
//    public void handlePaymentRequest(PaymentRequestedEvent event) {
//
//        PaymentRequest request = PaymentRequest.builder()
//                .packageId(event.packageId())
//                .amount(event.)
//                .currency("USD") // or get from event
//                .customerMobile(event.customerMobile())
//                .paymentMethod(event.paymentMethod())
//                .build();
//
//        paymentService.processPayment(request);
//    }
}
