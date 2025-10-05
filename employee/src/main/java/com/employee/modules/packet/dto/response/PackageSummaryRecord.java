package com.employee.modules.packet.dto.response;

import com.employee.general.enums.DeliveryStatus;
import com.employee.general.enums.DeliveryType;
import com.employee.general.enums.LocationStatus;
import com.employee.general.enums.PaymentStatus;

import java.time.LocalDateTime;

public record PackageSummaryRecord(
        Long id,
        String name,
        String trackingNumber,
        String senderMobile,
        String receiverMobile,
        DeliveryStatus deliveryStatus,
        PaymentStatus paymentStatus,
        LocationStatus locationStatus,
        DeliveryType deliveryType,

        LocalDateTime createdAt,
        LocalDateTime deliveredAt,
        Integer progress
){}
