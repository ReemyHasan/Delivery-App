package com.qlc.modules.shared.mapper;

import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.model.City;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CityMapper {
    public static CityDTO toDto(City city) {
        return new CityDTO(city.getId(), city.getNameEn(), city.getNameAr());
    }
}