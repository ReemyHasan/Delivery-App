package com.qlc.modules.warehouse.dto.response;

import com.qlc.general.enums.WarehouseType;
import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@Builder
public class WarehouseEmployeeDTO {

    private Long id;
    private String name;
    private String code;
    private WarehouseType type;
    private final GovernorateDTO governorate;
    private final CityDTO city;
    private final double latitude;
    private final double longitude;

    private String address;

    private ManagerDTO manager;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ManagerDTO {
        private Long id;
        private String fullName;
        private String phoneNumber;
    }
}
