package com.qlc.modules.packet.dto.response;


import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PackageDTO {
    private Long id;


    private String trackingNumber;
    private String barcodeImagePath;

    private String deliveryType;
    private String packageShape;

    private Double height;
    private Double width;
    private Double length;
    private Double radius;
    private Double weight;

    private GovernorateDTO originGovernorate;
    private CityDTO originCity;
    private GovernorateDTO destinationGovernorate;
    private CityDTO destinationCity;

    private String senderMobile;
    private String senderNationalId;
    private String receiverMobile;
    private Long receiverId;

    private Double lastDestinationLatitude;
    private Double lastDestinationLongitude;

    private Long paymentMethodId;

    private Double estimatedFee;
    private Double baseFee;
    private Double extraDistanceFee;
    private Double billableFee;
    private Double discount;

    private Long strategyId;
}
