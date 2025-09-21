package com.qlc.modules.payment.event;

import com.qlc.modules.payment.model.PaymentMethod;
import org.springframework.context.ApplicationEvent;

public class PaymentRequestedEvent  extends ApplicationEvent {

    private Long packageId;
    private PaymentMethod paymentMethod;
    public PaymentRequestedEvent(Object source) {
        super(source);
    }

    public PaymentRequestedEvent(Object source, Long packageId, PaymentMethod paymentMethod) {
        super(source);
        this.packageId = packageId;
        this.paymentMethod = paymentMethod;
    }

    public Long getPackageId() {
        return packageId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
}
