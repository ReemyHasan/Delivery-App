package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.DeliveryStatus;
import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.LocationStatus;
import com.qlc.general.enums.PaymentStatus;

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
