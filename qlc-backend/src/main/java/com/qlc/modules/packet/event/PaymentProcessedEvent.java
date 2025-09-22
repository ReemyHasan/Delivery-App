package com.qlc.modules.packet.event;

import com.qlc.modules.payment.dto.response.PaymentResult;
import org.springframework.context.ApplicationEvent;

public class PaymentProcessedEvent extends ApplicationEvent {

    private Long packageId;
    private PaymentResult paymentResult;
    public PaymentProcessedEvent(Object source) {
        super(source);
    }

    public PaymentProcessedEvent(Object source, Long packageId, PaymentResult paymentResult) {
        super(source);
        this.packageId = packageId;
        this.paymentResult = paymentResult;
    }

    public Long getPackageId() {
        return packageId;
    }

    public PaymentResult getpaymentResult() {
        return paymentResult;
    }
}
