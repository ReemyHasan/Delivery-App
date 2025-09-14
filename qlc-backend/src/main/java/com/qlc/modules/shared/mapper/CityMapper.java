package com.qlc.modules.shared.mapper;

import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.model.City;
import org.springframework.stereotype.Component;

@Component
public class CityMapper {
    public static CityDTO toDto(City city) {
        return new CityDTO(city.getId(), city.getNameEn(), city.getNameAr());
    }
}