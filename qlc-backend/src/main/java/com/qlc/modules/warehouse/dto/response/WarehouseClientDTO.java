package com.qlc.modules.warehouse.dto.response;

import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;

import java.math.BigDecimal;

public class WarehouseClientDTO {
    private final Long id;
    private final String name;
    private final String code;
    private final BigDecimal latitude;
    private final BigDecimal longitude;
    private final GovernorateDTO governorate;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public GovernorateDTO getGovernorate() {
        return governorate;
    }

    public CityDTO getCity() {
        return city;
    }

    private final CityDTO city;

    public WarehouseClientDTO(Long id,
                                     String name,
                                     String code,
                                     BigDecimal latitude,
                                     BigDecimal longitude,
                                     GovernorateDTO governorate,
                                     CityDTO city) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.latitude = latitude;
        this.longitude = longitude;
        this.governorate = governorate;
        this.city = city;
    }

}