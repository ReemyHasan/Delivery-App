package com.employee.modules.shared.dto.response;



public class ResetTokenResponse {

    private String resetToken;

    public ResetTokenResponse() {
    }

    public ResetTokenResponse(String resetToken) {
        this.resetToken = resetToken;
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }
}
