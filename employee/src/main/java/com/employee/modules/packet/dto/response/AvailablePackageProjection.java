package com.employee.modules.packet.dto.response;

import com.employee.general.enums.DeliveryType;
import com.employee.general.enums.LocationStatus;

import java.time.LocalDateTime;

public interface AvailablePackageProjection {
    Long getId();
    String getTrackingNumber();
    LocalDateTime getCreatedAt();
    LocationStatus getLocationStatus();
    DeliveryType getDeliveryType();
}
