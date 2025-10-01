package com.qlc.modules.packet.dto.request;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.PaymentResponsibility;
import com.qlc.general.enums.PaymentStatus;

public interface PackageForShipmentProjection {
    Long getId();
    Long getOriginWarehouseId();
    Long getCurrentLocationId();
    PaymentStatus getPaymentStatus();
    DeliveryType getDeliveryType();
    PaymentResponsibility getPaymentResponsibility();

}
