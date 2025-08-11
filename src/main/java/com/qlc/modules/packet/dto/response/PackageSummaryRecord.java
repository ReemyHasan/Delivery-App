package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.DeliveryStatus;
import com.qlc.general.enums.PaymentStatus;

import java.time.LocalDateTime;

    public record PackageSummaryRecord(
        Long id,
        String trackingNumber,
        String senderMobile,
        String receiverMobile,
        DeliveryStatus deliveryStatus,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt,
        LocalDateTime deliveredAt
    ){}
