package com.employee.modules.packet.dto.request;

import com.employee.general.enums.DeliveryType;
import com.employee.general.enums.PaymentResponsibility;
import com.employee.general.enums.PaymentStatus;

public interface PackageForShipmentProjection {
    Long getId();
    Long getOriginWarehouseId();
    Long getCurrentLocationId();
    PaymentStatus getPaymentStatus();
    DeliveryType getDeliveryType();
    PaymentResponsibility getPaymentResponsibility();

}
