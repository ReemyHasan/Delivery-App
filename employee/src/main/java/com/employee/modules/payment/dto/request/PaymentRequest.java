package com.employee.modules.payment.dto.request;



public class PaymentRequest {

    private double amount;
    private String currency;
    private Long paymentMethod;
    private String paymentResponsibility;

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setPaymentMethod(Long paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentResponsibility() {
        return paymentResponsibility;
    }

    public void setPaymentResponsibility(String paymentResponsibility) {
        this.paymentResponsibility = paymentResponsibility;
    }

    public PaymentRequest() {
    }

    public PaymentRequest(Builder builder) {
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.paymentMethod = builder.paymentMethod;
        this.paymentResponsibility = builder.paymentResponsibility;
    }


    public Long getPaymentMethod() {
        return paymentMethod;
    }

    public static class Builder{
        private double amount;
        private String currency;
        private Long paymentMethod;
        private String paymentResponsibility;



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

        public Builder paymentResponsibility(String paymentResponsibility){
            this.paymentResponsibility = paymentResponsibility;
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
