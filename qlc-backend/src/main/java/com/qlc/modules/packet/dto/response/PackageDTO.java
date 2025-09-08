package com.qlc.modules.packet.dto.response;

import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PackageDTO {
    private Long id;

    private String name;

    private String deliveryStatus;
    private String paymentStatus;
    private String locationStatus;
    private String transportMode;


    private String trackingNumber;
    private String barcodeImagePath;

    private String deliveryType;
    private String packageShape;

    private double height;
    private double width;
    private double length;
    private double radius;
    private double weight;
    private double size;
    private double extraDistance;

    private GovernorateDTO originGovernorate;
    private CityDTO originCity;
    private GovernorateDTO destinationGovernorate;
    private CityDTO destinationCity;



    private String senderAddress;
    private String receiverAddress;

    private String senderMobile;
    private String senderFullName;

    private String senderNationalId;
    private String receiverMobile;
//    private Long receiverId;
    private String receiverFullName;

    private double lastDestinationLatitude;
    private double lastDestinationLongitude;


    private double pickupLatitude;
    private double pickupLongitude;

    private PaymentMethodDTO paymentMethod;

    private double baseFee;
    private double billableFee;
    private double extraDistanceFee;
    private double discount;

    private double estimatedFee;
    private double actualFee;

    private Boolean senderVerified;

    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;

    private Integer progressPercentage;
//    private Long strategyId;
}
