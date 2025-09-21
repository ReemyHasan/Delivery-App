package com.qlc.modules.payment.dto.request;

import com.qlc.modules.payment.model.PaymentMethod;

import java.math.BigDecimal;
import java.util.Map;

public class PaymentRequest {
    private Long packageId;
    private BigDecimal amount;
    private String currency;
    private PaymentMethod paymentMethod;

    public PaymentRequest() {
    }

    public PaymentRequest(Builder builder) {
        this.packageId = builder.packageId;
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.paymentMethod = builder.paymentMethod;
    }

    public Long getPackageId() {
        return packageId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public static class Builder{
        private Long packageId;
        private BigDecimal amount;
        private String currency;
        private PaymentMethod paymentMethod;



        public Builder packageId(Long packageId){
            this.packageId = packageId;
            return this;
        }
        public Builder amount(BigDecimal amount){
            this.amount = amount;
            return this;
        }
        public Builder currency(String currency){
            this.currency = currency;
            return this;
        }
        public Builder paymentMethod(PaymentMethod paymentMethod){
            this.paymentMethod = paymentMethod;
            return this;
        }

        public PaymentRequest build(){
            return new PaymentRequest(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }

}
