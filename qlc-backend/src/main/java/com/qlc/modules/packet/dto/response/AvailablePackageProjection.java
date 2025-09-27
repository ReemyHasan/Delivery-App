package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.LocationStatus;

import java.time.LocalDateTime;

public interface AvailablePackageProjection {
    Long getId();
    String getTrackingNumber();
    LocalDateTime getCreatedAt();
    LocationStatus getLocationStatus();
    DeliveryType getDeliveryType();
}
