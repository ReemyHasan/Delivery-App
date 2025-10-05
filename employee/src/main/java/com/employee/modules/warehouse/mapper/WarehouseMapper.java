package com.employee.modules.warehouse.mapper;


import com.employee.modules.shared.mapper.CityMapper;
import com.employee.modules.shared.mapper.GovernorateMapper;
import com.employee.modules.warehouse.dto.response.WarehouseClientDTO;
import com.employee.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.employee.modules.warehouse.model.Warehouse;
import org.springframework.stereotype.Component;

@Component
public class WarehouseMapper {

    public static WarehouseEmployeeDTO toEmployeeDTO(Warehouse warehouse) {
        if (warehouse == null) return null;

        return WarehouseEmployeeDTO.builder()
                .id(warehouse.getId())
                .name(warehouse.getName())
                .code(warehouse.getCode())
                .type(warehouse.getType())
                .address(warehouse.getAddress())
                .longitude(warehouse.getLongitude())
                .latitude(warehouse.getLatitude())
                .governorate(
                        warehouse.getGovernorate() == null ? null : GovernorateMapper.toDto(warehouse.getGovernorate())

                )
                .city(
                        warehouse.getCity() == null ? null : CityMapper.toDto(warehouse.getCity())

                )
                .manager(warehouse.getManager() != null ?
                        WarehouseEmployeeDTO.ManagerDTO.builder()
                                .id(warehouse.getManager().getId())
                                .fullName(warehouse.getManager().getFullName())
                                .phoneNumber(warehouse.getManager().getPhoneNumber())
                                .build()
                        : null)
                .mainWarehouse(warehouse.getMainWarehouse() != null ?toClientDTO(warehouse.getMainWarehouse()) : null)
                .build();
    }


    public static WarehouseClientDTO toClientDTO(Warehouse warehouse) {
        if (warehouse == null) return null;

        return WarehouseClientDTO.builder()
                .id(warehouse.getId())
                .name(warehouse.getName())
                .code(warehouse.getCode())
                .address(warehouse.getAddress())
                .longitude(warehouse.getLongitude())
                .latitude(warehouse.getLatitude())
                .governorate(
                        warehouse.getGovernorate() == null ? null : GovernorateMapper.toDto(warehouse.getGovernorate())

                )
                .city(
                        warehouse.getCity() == null ? null : CityMapper.toDto(warehouse.getCity())

                )
                .build();
    }

}
