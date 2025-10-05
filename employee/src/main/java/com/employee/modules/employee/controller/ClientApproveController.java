package com.employee.modules.employee.controller;

import com.employee.general.constants.RouteConstants;
import com.employee.general.response.ApiResponse;
import com.employee.modules.client.dto.response.EmployeeClientResponse;
import com.employee.modules.employee.dto.request.VerifyClientProfileRequest;
import com.employee.modules.employee.dto.request.VerifyUpdateClientProfileRequest;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.service.ClientApproveService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class ClientApproveController {

    @Autowired
    private ClientApproveService clientApproveService;

    @GetMapping(RouteConstants.EmployeeVerifyClient.VIEW_CLIENT)
    public ResponseEntity<ApiResponse<EmployeeClientResponse>> findByPhoneNumber(
            @PathVariable String phoneNumber,
            @AuthenticationPrincipal Employee employee) {
        EmployeeClientResponse dto = clientApproveService.findByPhoneNumber(phoneNumber, employee);

        return ResponseEntity.ok(new ApiResponse<>(true, "", dto));
    }


    @PostMapping(RouteConstants.EmployeeVerifyClient.UPDATE_VERIFY)
    public ResponseEntity<ApiResponse<EmployeeClientResponse>> verifyUpdateClient(
            @PathVariable String phoneNumber,
            @RequestBody @Valid VerifyUpdateClientProfileRequest request,
            @AuthenticationPrincipal Employee employee) {
        EmployeeClientResponse dto = clientApproveService.updateProfile(request, phoneNumber, employee);

        return ResponseEntity.ok(new ApiResponse<>(true, "", dto));
    }


    @PostMapping(RouteConstants.EmployeeVerifyClient.VERIFY)
    public ResponseEntity<ApiResponse<EmployeeClientResponse>> verifyClient(
            @PathVariable String phoneNumber,
            @RequestBody @Valid VerifyClientProfileRequest request,
            @AuthenticationPrincipal Employee employee) {
        EmployeeClientResponse dto = clientApproveService.verifyClient(request, phoneNumber, employee);

        return ResponseEntity.ok(new ApiResponse<>(true, "", dto));
    }

}
