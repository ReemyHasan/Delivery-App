package com.employee.modules.payment.dto.response;

public class PaymentResponse {
    private final PaymentResult paymentResult;
    private final PaymentMethodDTO paymentMethod;
    private final String transactionDescription;
    private final String chosenCurrency;

    public PaymentResponse(PaymentResult paymentResult, PaymentMethodDTO paymentMethod, String transactionDescription, String chosenCurrency) {
        this.paymentResult = paymentResult;
        this.paymentMethod = paymentMethod;
        this.transactionDescription = transactionDescription;
        this.chosenCurrency = chosenCurrency;
    }

    public PaymentResult getPaymentResult() { return paymentResult; }
    public PaymentMethodDTO getPaymentMethod() { return paymentMethod; }
    public String getTransactionDescription() { return transactionDescription; }

    public String getChosenCurrency() {
        return chosenCurrency;
    }
}
