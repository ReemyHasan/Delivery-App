package com.employee.modules.payment.dto.response;

public class PaymentResult {
    private boolean successful;
    private Long packageId;
    private String errorCode;
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public Long getPackageId() {
        return packageId;
    }



    public String getErrorCode() {
        return errorCode;
    }

    public PaymentResult(){}

    public PaymentResult(boolean successful, Long packageId , String errorCode, String message) {
        this.successful = successful;
        this.packageId = packageId;
        this.errorCode = errorCode;
        this.message = message;

    }
}
