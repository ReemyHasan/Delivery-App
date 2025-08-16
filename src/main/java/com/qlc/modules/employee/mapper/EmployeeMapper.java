package com.qlc.modules.employee.mapper;


import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.employee.dto.response.EmployeeDTO;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.shared.mapper.CityMapper;
import com.qlc.modules.shared.mapper.GovernorateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeMapper {


    private final MediaService mediaService;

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
                mediaService.getPublicUrl(employee.getProfileImage())
        );
    }
}
