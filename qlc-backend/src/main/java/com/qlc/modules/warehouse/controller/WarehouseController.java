package com.qlc.modules.warehouse.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.warehouse.dto.request.FilterWarehousesList;
import com.qlc.modules.warehouse.dto.response.WarehouseClientDTO;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.qlc.modules.warehouse.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@Validated
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping(RouteConstants.ClientWarehouse.WAREHOUSES)
    public ResponseEntity<ApiResponse<List<WarehouseClientDTO>>> clientWarehouses(
            @Valid @ModelAttribute FilterWarehousesList request){

        List<WarehouseClientDTO> response = warehouseService.getSuggestedWarehouses(request);
        return ResponseEntity.ok( new ApiResponse<>(true, "", response));

    }



    @GetMapping(RouteConstants.EmployeeWarehouse.WAREHOUSES)
    public ResponseEntity<ApiResponse<List<WarehouseEmployeeDTO>>> employeeWarehouses(
            @Valid @ModelAttribute FilterWarehousesList request){

        List<WarehouseEmployeeDTO> response = warehouseService.getEmployeeSuggestedWarehouses(request);
        return ResponseEntity.ok( new ApiResponse<>(true, "", response));

    }


}
