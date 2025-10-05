package com.employee.modules.employee.mapper;


import com.employee.infrastructure.service.MediaService;
import com.employee.modules.employee.dto.response.EmployeeDTO;
import com.employee.modules.employee.dto.response.PermissionResponse;
import com.employee.modules.employee.dto.response.RoleDTO;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.model.Role;
import com.employee.modules.shared.mapper.CityMapper;
import com.employee.modules.shared.mapper.GovernorateMapper;
import com.employee.modules.warehouse.mapper.WarehouseMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class EmployeeMapper {


    private final MediaService mediaService;
    private final WarehouseMapper warehouseMapper;

    public EmployeeMapper(MediaService mediaService, WarehouseMapper warehouseMapper) {
        this.mediaService = mediaService;
        this.warehouseMapper = warehouseMapper;
    }

    public List<PermissionResponse> mapRolePermissions(Employee employee) {
        if (employee.getRole() == null || employee.getRole().getPermissions() == null) {
            return Collections.emptyList();
        }

        return employee.getRole().getPermissions()
                .stream()
                .map(p -> PermissionResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .build())
                .toList();
    }

    public EmployeeDTO toDto(Employee employee) {
        return new EmployeeDTO(employee.getId(),
                employee.getFullName(),
                employee.getNationalId(),
                employee.getPhoneNumber(),
                employee.getStatus(),
                employee.getGender(),
                employee.getEmail(),
                employee.getBirthDate(),
                employee.getPreferredLanguage(),
                employee.getGovernorate() == null ? null : GovernorateMapper.toDto(employee.getGovernorate()),
                employee.getCity() == null ? null : CityMapper.toDto(employee.getCity()),
                employee.getHomeAddress(),
                employee.getCreatedAt(),
                mediaService.getPublicUrl(employee.getProfileImage()),
                WarehouseMapper.toEmployeeDTO(employee.getWarehouse()),
                employee.getRole() == null ? null : toRoleDTO(employee.getRole()),

                mapRolePermissions(employee),
                employee.getFcmToken()
        );
    }
    public RoleDTO toRoleDTO(Role role){
        return new RoleDTO(role.getId(),role.getName());
    }
}
