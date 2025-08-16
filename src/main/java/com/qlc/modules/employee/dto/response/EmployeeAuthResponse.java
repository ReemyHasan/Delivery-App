package com.qlc.modules.employee.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmployeeAuthResponse {
    private String token;
    private EmployeeDTO employeeDTO;


}