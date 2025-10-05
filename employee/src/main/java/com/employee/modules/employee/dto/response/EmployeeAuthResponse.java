package com.employee.modules.employee.dto.response;

public class EmployeeAuthResponse {
    private String token;
    private EmployeeDTO employee;
    private String refreshToken;

    public EmployeeAuthResponse(String token, EmployeeDTO employee, String refreshToken) {
        this.token = token;
        this.employee = employee;
        this.refreshToken = refreshToken;

    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public EmployeeDTO getEmployee() {
        return employee;
    }

    public void setEmployee(EmployeeDTO employee) {
        this.employee = employee;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}