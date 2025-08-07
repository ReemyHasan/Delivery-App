package com.qlc.modules.packet.model;

import com.qlc.general.enums.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;

@Entity
@Table(name = "packages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE packages SET deleted_at = NOW() WHERE id = ?")
public class Package {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String trackingNumber;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus deliveryStatus = DeliveryStatus.CREATED;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Enumerated(EnumType.STRING)
    private LocationStatus locationStatus = LocationStatus.AT_SENDER_LOCATION;

    @Enumerated(EnumType.STRING)
    private DeliveryType deliveryType;

    private boolean isUrgent = false;

    private String paymentMethodId;

    @Enumerated(EnumType.STRING)
    private PackageShape packageShape = PackageShape.BOX;

    private Float height;
    private Float width;
    private Float length;
    private Float radius;
    private Float weight;

    private Float estimatedFee;
    private Float actualFee;

    private Long feeCalcStrategyUsedId;

    private Long senderId;
    private String senderMobile;
    private String senderNationalId;
    private boolean senderVerified = false;

    private Long receiverId;
    private String receiverMobile;
    private String receiverNationalId;

    private Long originGovernorateId;
    private Long originCityId;
    private Long destinationGovernorateId;
    private Long destinationCityId;

//    private Warehouse currentLocation;

    private Long assignedDriverId;
    private Long packageGroupId;

    private boolean deleted = false;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}