package com.employee.modules.employee.dto.request;

public class VerifyClientProfileRequest {

    private String status;
    private String rejection_reason;

    public VerifyClientProfileRequest() {
    }

    public VerifyClientProfileRequest(String status, String rejection_reason) {
        this.status = status;
        this.rejection_reason = rejection_reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRejection_reason() {
        return rejection_reason;
    }

    public void setRejection_reason(String rejection_reason) {
        this.rejection_reason = rejection_reason;
    }
}
