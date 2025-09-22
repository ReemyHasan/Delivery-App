package com.qlc.modules.payment.dto.response;

import com.qlc.general.enums.PaymentStatus;

import java.util.Map;

public class PaymentResult {
    private boolean successful;
    private Long packageId;
    private String errorCode;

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

    public PaymentResult(boolean successful, Long packageId , String errorCode) {
        this.successful = successful;
        this.packageId = packageId;
        this.errorCode = errorCode;
    }
}
