package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.general.utils.PaginatedResponse;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.dto.request.*;
import com.qlc.modules.packet.dto.response.HandledPackagesSummaryRecord;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.dto.response.PackageSummaryRecord;
import com.qlc.modules.packet.service.EmployeePackageService;
import com.qlc.modules.payment.dto.response.PaymentResult;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import static com.qlc.general.constants.Constants.DEFAULT_PAGE_SIZE;
import static com.qlc.general.utils.PublicFunctions.getMessage;

@RestController
public class EmployeePackageController {

    private final EmployeePackageService verificationService;

    public EmployeePackageController(EmployeePackageService verificationService) {
        this.verificationService = verificationService;
    }

    @PostMapping(RouteConstants.EmployeePackage.APPROVE_PACKAGE)
    public ResponseEntity<ApiResponse<Void>> verifyPackage(@AuthenticationPrincipal Employee employee,
                                                           @PathVariable Long packageId,
                                                                 @RequestBody VerifyPackageRequest request) {
        verificationService.verifyPackage(employee, request, packageId);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_has_handled_successfully"), null));
    }

    @PutMapping(RouteConstants.EmployeePackage.UPDATE_PACKAGE)
    public ResponseEntity<ApiResponse<PackageDTO>> updatePackage(@AuthenticationPrincipal Employee employee,
                                                           @PathVariable Long packageId,
                                                                 @Valid @RequestBody EmployeeUpdatePackageRequest request) throws BadRequestException {
        PackageDTO packageDTO = verificationService.updatePackageByEmployee(packageId, request, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_has_handled_successfully"), packageDTO));
    }

//    @PostMapping(RouteConstants.EmployeePackage.CHANGE_LOCATION)
//    public ResponseEntity<ApiResponse<Void>> changePackageLocation(@AuthenticationPrincipal Employee employee,
//                                                                      @PathVariable Long packageId,
//                                                                      @Valid @RequestBody ChangePackageLocationRequest request) throws BadRequestException {
//        verificationService.changePackageLocation(packageId, employee, request);
//        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_location_update_successfully"), null));
//    }
//
//    @PostMapping(RouteConstants.EmployeePackage.MARK_IN_TRANSIT)
//    public ResponseEntity<ApiResponse<Void>> markInTransit(@AuthenticationPrincipal Employee employee,
//                                                                   @PathVariable Long packageId,
//                                                                   @Valid @RequestBody ChangePackageLocationRequest request) throws BadRequestException {
//        verificationService.markInTransit(packageId, employee, request);
//        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_location_update_successfully"), null));
//    }



//    @PostMapping(RouteConstants.EmployeePackage.RECEIVE_PACKAGE_AT_LOCATION)
//    public ResponseEntity<ApiResponse<Void>> receivePackageAtLocation(@AuthenticationPrincipal Employee employee,
//                                                                 @PathVariable Long packageId) throws BadRequestException {
//        verificationService.receivePackageAtLocation(packageId, employee);
//        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_has_handled_successfully"), null));
//    }
//
//    @PostMapping(RouteConstants.EmployeePackage.SEND_PACKAGE_TO_LOCATION)
//    public ResponseEntity<ApiResponse<Void>> sendPackageToLocation(@AuthenticationPrincipal Employee employee,
//                                                                   @PathVariable Long packageId,
//                                                                   @RequestBody UpdatePackageLocationRequest request) throws BadRequestException {
//        verificationService.sendPackageToLocation(packageId, request, employee);
//        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_has_handled_successfully"), null));
//    }

    @GetMapping(RouteConstants.EmployeePackage.GET_PACKAGE)
    public ResponseEntity<ApiResponse<PackageDTO>> getPackage(
            @AuthenticationPrincipal Employee employee,
            @PathVariable Long packageId) throws BadRequestException {
        PackageDTO packageDTO = verificationService.getPackage(packageId, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, "", packageDTO));
    }
    @GetMapping(RouteConstants.EmployeePackage.GET_TRACKING_PACKAGE)
    public ResponseEntity<ApiResponse<PackageDTO>> getPackage(
            @AuthenticationPrincipal Employee employee,
            @PathVariable String trackingNumber) throws BadRequestException {
        PackageDTO packageDTO = verificationService.getPackage(trackingNumber, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, "", packageDTO));
    }



    @PostMapping(RouteConstants.EmployeePackage.EMPLOYEE_APPROVE_CASH_PAYMENT)
    public ResponseEntity<ApiResponse<PaymentResult>> approveCashPayment(
            @AuthenticationPrincipal Employee employee,
            @PathVariable Long packageId) throws BadRequestException {
        verificationService.approveCashPayment(packageId, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("payment_success"), null));
    }

}