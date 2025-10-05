package com.employee.modules.warehouse.controller;

import com.employee.general.constants.RouteConstants;
import com.employee.general.response.ApiResponse;
import com.employee.modules.warehouse.dto.request.FilterWarehousesList;
import com.employee.modules.warehouse.dto.response.WarehouseClientDTO;
import com.employee.modules.warehouse.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@Validated
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }




}
