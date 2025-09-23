package com.qlc.modules.payment.dto.request;

import java.math.BigDecimal;

public class PaymentRequest {

    private double amount;
    private String currency;
    private Long paymentMethod;

    public PaymentRequest() {
    }

    public PaymentRequest(Builder builder) {
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.paymentMethod = builder.paymentMethod;
    }


    public Long getPaymentMethod() {
        return paymentMethod;
    }

    public static class Builder{
        private double amount;
        private String currency;
        private Long paymentMethod;



        public Builder amount(double amount){
            this.amount = amount;
            return this;
        }
        public Builder currency(String currency){
            this.currency = currency;
            return this;
        }
        public Builder paymentMethod(Long paymentMethod){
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
