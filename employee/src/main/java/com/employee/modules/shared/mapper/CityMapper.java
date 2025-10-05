package com.employee.modules.shared.mapper;

import com.employee.modules.shared.dto.response.CityDTO;
import com.employee.modules.shared.model.City;
import org.springframework.stereotype.Component;

@Component
public class CityMapper {
    public static CityDTO toDto(City city) {
        return new CityDTO(city.getId(), city.getNameEn(), city.getNameAr());
    }
}