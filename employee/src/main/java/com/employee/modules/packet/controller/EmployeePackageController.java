package com.employee.modules.packet.controller;

import com.employee.general.constants.RouteConstants;
import com.employee.general.response.ApiResponse;
import com.employee.general.utils.PaginatedResponse;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.packet.dto.request.EmployeeFilterPackagesList;
import com.employee.modules.packet.dto.request.EmployeeUpdatePackageRequest;
import com.employee.modules.packet.dto.request.VerifyPackageRequest;
import com.employee.modules.packet.dto.response.AvailablePackageProjection;
import com.employee.modules.packet.dto.response.PackageDTO;
import com.employee.modules.packet.dto.response.PackageSummaryRecord;
import com.employee.modules.packet.service.EmployeePackageService;
import com.employee.modules.payment.dto.response.PaymentResult;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import static com.employee.general.constants.Constants.DEFAULT_PAGE_SIZE;
import static com.employee.general.utils.PublicFunctions.getMessage;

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


    @GetMapping(RouteConstants.EmployeePackage.GET_AVAILABLE_PACKAGES_FOR_SHIPMENT)
    public ResponseEntity<ApiResponse<PaginatedResponse<AvailablePackageProjection>>> getAvailablePackagesForShipment(
            @RequestParam(defaultValue = "0") int page,
            @AuthenticationPrincipal Employee employee) {

        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE, Sort.by("createdAt").descending());

        Page<AvailablePackageProjection> responsePage = verificationService.getAvailablePackagesForShipment(employee, pageable);

        PaginatedResponse<AvailablePackageProjection> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );

        return ResponseEntity.ok(new ApiResponse<>(true, "", paginatedResponse));
    }

    @GetMapping(RouteConstants.EmployeePackage.GET_PACKAGES)
    public ResponseEntity<ApiResponse<PaginatedResponse<PackageSummaryRecord>>> getPackages(
            @AuthenticationPrincipal Employee employee,
            @ModelAttribute EmployeeFilterPackagesList request,
            @RequestParam(defaultValue = "0") int page) throws BadRequestException {

        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE);


        Page<PackageSummaryRecord> responsePage = verificationService.getPackages(request, employee, pageable);

        PaginatedResponse<PackageSummaryRecord> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );

        return ResponseEntity.ok( new ApiResponse<>(true, "", paginatedResponse));
    }

    @PostMapping(RouteConstants.EmployeePackage.DELIVER_FINAL_CLIENT)
    public ResponseEntity<ApiResponse<PackageDTO>> deliverFinalClient(
            @PathVariable String trackingId,
            @AuthenticationPrincipal Employee employee) {

        PackageDTO packageDTO = verificationService.deliverClientPackage(trackingId, employee);

        return ResponseEntity.ok(new ApiResponse<>(true, "", packageDTO));
    }

}