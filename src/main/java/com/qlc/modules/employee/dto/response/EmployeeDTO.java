package com.qlc.modules.employee.dto.response;

import com.qlc.general.enums.Gender;
import com.qlc.general.enums.Language;
import com.qlc.modules.employee.model.EmployeeStatus;
import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class EmployeeDTO {

    private Long id;
    private String fullName;
    private String nationalId;
    private String phoneNumber;
    private EmployeeStatus status;
    private Gender gender;
    private String email;
    private LocalDate birthDate;
    private Language preferredLanguage;
    private GovernorateDTO governorate;
    private CityDTO city;
    private String homeAddress;
    private LocalDateTime createdAt;


    private String profileImage;
    private WarehouseEmployeeDTO warehouse;

    private RoleDTO role;

    private List<PermissionResponse> permissions;


}
