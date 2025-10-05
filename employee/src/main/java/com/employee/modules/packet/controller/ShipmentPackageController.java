package com.employee.modules.packet.controller;

import com.employee.general.constants.RouteConstants;
import com.employee.general.response.ApiResponse;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.packet.dto.request.IgnorePackageRequest;
import com.employee.modules.packet.dto.response.ShipmentPackageUpdateResponse;
import com.employee.modules.packet.service.ShipmentPackageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.employee.general.utils.PublicFunctions.getMessage;

@RestController
public class ShipmentPackageController {
    private final ShipmentPackageService shipmentPackageService;

    public ShipmentPackageController(ShipmentPackageService shipmentPackageService) {
        this.shipmentPackageService = shipmentPackageService;
    }

    @PostMapping(RouteConstants.EmployeeShipment.DISPATCH_PACKAGE)
    public ResponseEntity<ApiResponse<ShipmentPackageUpdateResponse>> dispatchPackage(
            @PathVariable Long shipmentId,
            @PathVariable String trackingNumber,
            @AuthenticationPrincipal Employee employee) {

        ShipmentPackageUpdateResponse updated = shipmentPackageService.dispatchPackage(shipmentId, trackingNumber, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_dispatched_successfully"), updated));

    }

    @PostMapping(RouteConstants.EmployeeShipment.IGNORE_PACKAGE)
    public ResponseEntity<ApiResponse<ShipmentPackageUpdateResponse>> ignorePackage(
            @PathVariable Long shipmentId,
            @PathVariable String trackingNumber,
            @RequestBody IgnorePackageRequest request,
            @AuthenticationPrincipal Employee employee) {

        ShipmentPackageUpdateResponse updated = shipmentPackageService.ignorePackage(shipmentId, trackingNumber, request, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_ignored"), updated));

    }


    @PostMapping(RouteConstants.EmployeeShipment.CHECK_ARRIVAL_PACKAGE)
    public ResponseEntity<ApiResponse<ShipmentPackageUpdateResponse>> deliverPackage(
            @PathVariable Long shipmentId,
            @PathVariable String trackingNumber,
            @AuthenticationPrincipal Employee employee) {

        ShipmentPackageUpdateResponse updated = shipmentPackageService.deliverPackage(shipmentId, trackingNumber, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("package_checked_arrival_successfully"), updated));

    }
}
