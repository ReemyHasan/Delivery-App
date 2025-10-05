package com.employee.modules.shared.mapper;

import com.employee.modules.shared.dto.response.GovernorateDTO;
import com.employee.modules.shared.model.Governorate;
import org.springframework.stereotype.Component;


@Component
public class GovernorateMapper {
    public static GovernorateDTO toDto(Governorate governorate) {
        return new GovernorateDTO(governorate.getId(), governorate.getNameEn(), governorate.getNameAr());
    }
}