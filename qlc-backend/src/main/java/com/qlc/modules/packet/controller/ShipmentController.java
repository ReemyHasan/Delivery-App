package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.exception.BadRequestException;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.dto.request.CreateShipmentRequest;
import com.qlc.modules.packet.dto.response.ShipmentResponse;
import com.qlc.modules.packet.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
}
