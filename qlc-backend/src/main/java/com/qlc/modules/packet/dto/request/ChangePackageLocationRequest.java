package com.qlc.modules.packet.dto.request;

import com.qlc.general.enums.LocationStatus;
import com.qlc.general.enums.TransportMode;
import com.qlc.general.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ChangePackageLocationRequest {

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = LocationStatus.class)
    @NotBlank(message = "{field.not_blank}")
    private String newStatus;

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }
}
