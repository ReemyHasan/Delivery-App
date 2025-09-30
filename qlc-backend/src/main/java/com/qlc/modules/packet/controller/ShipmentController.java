package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.enums.ShipmentStatus;
import com.qlc.general.exception.BadRequestException;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.dto.request.CreateShipmentRequest;
import com.qlc.modules.packet.dto.response.ShipmentResponse;
import com.qlc.modules.packet.dto.response.ShipmentSummary;
import com.qlc.modules.packet.service.ShipmentService;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@RestController
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @PostMapping(RouteConstants.EmployeeShipment.CREATE)
    public ResponseEntity<ApiResponse<ShipmentResponse>> createShipment(
            @Valid @RequestBody CreateShipmentRequest request,
            @AuthenticationPrincipal Employee employee) throws BadRequestException {

        ShipmentResponse response = shipmentService.createShipment(request, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("shipment_created_successfully"), response));
    }
    @GetMapping(RouteConstants.EmployeeShipment.SHIPMENT_ALLOWED_WAREHOUSES)
    public ResponseEntity<ApiResponse<List<WarehouseEmployeeDTO>>> employeeWarehouses(
            @AuthenticationPrincipal Employee employee){

        List<WarehouseEmployeeDTO> response = shipmentService.getAllowedWarehousesForShipment(employee);
        return ResponseEntity.ok( new ApiResponse<>(true, "", response));

    }

    @GetMapping(RouteConstants.EmployeeShipment.GET_BY_PACKET_SHOP)
    public ResponseEntity<ApiResponse<List<ShipmentSummary>>> getShipments(
            @AuthenticationPrincipal Employee employee) {

        List<ShipmentSummary> response = shipmentService.getShipments(employee);
        return ResponseEntity.ok(new ApiResponse<>(true, "", response));
    }

    @GetMapping(RouteConstants.EmployeeShipment.GET_BY_ID)
    public ResponseEntity<ApiResponse<ShipmentResponse>> getShipmentById(
            @AuthenticationPrincipal Employee employee,
            @PathVariable Long shipmentId) throws BadRequestException {

        ShipmentResponse response = shipmentService.getShipmentById(shipmentId, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, "", response));
    }

    @GetMapping(RouteConstants.EmployeeShipment.MY_ASSIGNED)
    public ResponseEntity<ApiResponse<List<ShipmentSummary>>> getMyAssignedShipments(
            @AuthenticationPrincipal Employee employee,
            @RequestParam(required = false) ShipmentStatus status) {

        List<ShipmentSummary> response = shipmentService.getAssignedShipmentsForDriver(employee, status);
        return ResponseEntity.ok(new ApiResponse<>(true, "", response));
    }

    @PostMapping(RouteConstants.EmployeeShipment.MARK_IN_TRANSIT)
    public ResponseEntity<ApiResponse<ShipmentResponse>> markShipmentInTransit(
            @AuthenticationPrincipal Employee employee,
            @PathVariable Long shipmentId) throws BadRequestException {

        ShipmentResponse response = shipmentService.markShipmentInTransit(employee, shipmentId);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("shipment_status_changed_successfully"), response));
    }

    @PostMapping(RouteConstants.EmployeeShipment.MARK_IN_DELIVERED)
    public ResponseEntity<ApiResponse<ShipmentResponse>> markShipmentAsDelivered(
            @AuthenticationPrincipal Employee employee,
            @PathVariable Long shipmentId) throws BadRequestException {

        ShipmentResponse response = shipmentService.markShipmentDelivered(employee, shipmentId);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("shipment_status_changed_successfully"), response));
    }

}
