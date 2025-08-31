package com.qlc.modules.warehouse.dto.response;

import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.math.BigDecimal;

@Builder
@Data
@AllArgsConstructor
public class WarehouseClientDTO {
    private final Long id;
    private final String name;
    private final String code;
    private final double latitude;
    private final double longitude;
    private String address;

    private final GovernorateDTO governorate;
    private final CityDTO city;


}