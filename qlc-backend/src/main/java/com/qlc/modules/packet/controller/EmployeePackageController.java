package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.dto.request.VerifyPackageRequest;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.service.EmployeePackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@RestController
@RequiredArgsConstructor
public class EmployeePackageController {

    private final EmployeePackageService verificationService;

    @PostMapping(RouteConstants.EmployeePackage.APPROVE_PACKAGE)
    public ResponseEntity<ApiResponse<Void>> verifyPackage(@AuthenticationPrincipal Employee employee,
                                                           @PathVariable Long packageId,
                                                                 @RequestBody VerifyPackageRequest request) {
        verificationService.verifyPackage(employee, request, packageId);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_has_handled_successfully"), null));
    }
}