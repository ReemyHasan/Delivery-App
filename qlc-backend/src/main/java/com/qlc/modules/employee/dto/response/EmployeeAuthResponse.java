package com.qlc.modules.employee.dto.response;

public class EmployeeAuthResponse {
    private String token;
    private EmployeeDTO employee;

    public EmployeeAuthResponse(String token, EmployeeDTO employee) {
        this.token = token;
        this.employee = employee;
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
}