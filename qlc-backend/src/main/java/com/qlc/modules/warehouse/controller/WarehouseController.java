package com.qlc.modules.warehouse.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.warehouse.dto.request.FilterWarehousesList;
import com.qlc.modules.warehouse.dto.response.WarehouseClientDTO;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.qlc.modules.warehouse.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@RestController
@RequiredArgsConstructor
@Validated
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping(RouteConstants.ClientWarehouse.WAREHOUSES)
    public ResponseEntity<ApiResponse<List<WarehouseClientDTO>>> clientWarehouses(
            @Valid @RequestBody(required = true) FilterWarehousesList request,
            @RequestHeader("Authorization") String authHeader){

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            List<WarehouseClientDTO> response = warehouseService.getSuggestedWarehouses(request);
            return ResponseEntity.ok( new ApiResponse<>(true, "", response));

        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }



    @PostMapping(RouteConstants.EmployeeWarehouse.WAREHOUSES)
    public ResponseEntity<ApiResponse<List<WarehouseEmployeeDTO>>> employeeWarehouses(
            @Valid @RequestBody(required = true) FilterWarehousesList request,
            @RequestHeader("Authorization") String authHeader){

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            List<WarehouseEmployeeDTO> response = warehouseService.getEmployeeSuggestedWarehouses(request);
            return ResponseEntity.ok( new ApiResponse<>(true, "", response));

        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }


}
