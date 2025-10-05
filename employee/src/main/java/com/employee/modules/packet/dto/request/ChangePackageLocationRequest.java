package com.employee.modules.packet.dto.request;

import com.employee.general.enums.LocationStatus;
import com.employee.general.utils.validation.EnumValue;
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
