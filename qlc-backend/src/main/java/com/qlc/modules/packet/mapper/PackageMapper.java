package com.qlc.modules.packet.mapper;


import com.qlc.general.enums.DeliveryStatus;
import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.mapper.PaymentMethodMapper;
import com.qlc.modules.shared.mapper.CityMapper;
import com.qlc.modules.shared.mapper.GovernorateMapper;
import org.springframework.stereotype.Component;

@Component
public class PackageMapper {
    private final MediaService mediaService;

    public PackageMapper(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    public PackageDTO toDto(PackageEntity entity) {
        if (entity == null) return null;

        Integer progress = null;
        if (entity.getLocationStatus() != null) {
            progress = entity.getLocationStatus().getProgress();
        }



        String originAddress = entity.getOriginGovernorate().getNameEn()+","+entity.getOriginCity().getNameEn()+","+
                entity.getOriginGovernorate().getNameAr()+","+
                entity.getOriginCity().getNameAr();

        String destinationAddress = entity.getDestinationGovernorate().getNameEn()+","+entity.getDestinationCity().getNameEn()+","+
                entity.getDestinationGovernorate().getNameAr()+","+
                entity.getDestinationCity().getNameAr();

        return PackageDTO.builder()
                .id(entity.getId())
                .trackingNumber(entity.getTrackingNumber())
                .name(entity.getName())
                .barcodeImagePath(mediaService.getPublicUrl(entity.getBarcodeImagePath()))
                .deliveryStatus(entity.getDeliveryStatus().name())
                .paymentStatus(entity.getPaymentStatus().name())
                .locationStatus(entity.getLocationStatus().name())
                .transportMode(entity.getTransportMode().name())
                .receiverFullName(entity.getReceiverFullName())
                .senderFullName(entity.getSenderFullName())
                .deliveryType(entity.getDeliveryType().name())
                .packageShape(entity.getPackageShape().name())
                .height(entity.getHeight())
                .width(entity.getWidth())
                .length(entity.getLength())
                .radius(entity.getRadius())
                .weight(entity.getWeight())
                .size(entity.getSize())
                .originGovernorate(GovernorateMapper.toDto(entity.getOriginGovernorate()))
                .originCity(CityMapper.toDto(entity.getOriginCity()))
                .destinationGovernorate(GovernorateMapper.toDto(entity.getDestinationGovernorate()))
                .senderAddress(originAddress)
                .receiverAddress(destinationAddress)
                .destinationCity(CityMapper.toDto(entity.getDestinationCity()))
                .senderMobile(entity.getSenderMobile())
                .senderNationalId(entity.getSenderNationalId())
                .receiverMobile(entity.getReceiverMobile())
//                .receiverId(entity.getReceiverId())
                .lastDestinationLatitude(entity.getLastDestinationLatitude())
                .lastDestinationLongitude(entity.getLastDestinationLongitude())
                .pickupLatitude(entity.getPickupLatitude())
                .pickupLongitude(entity.getPickupLongitude())
                .paymentMethod(PaymentMethodMapper.toDto(entity.getPaymentMethod()))
                .estimatedFee(entity.getEstimatedFee())
                .baseFee(entity.getBaseFee())
                .extraDistanceFee(entity.getExtraDistanceFee())
                .billableFee(entity.getBillableFee())
                .discount(entity.getDiscount())
                .actualFee(entity.getActualFee())
                .senderVerified(entity.getSenderVerified())
                .createdAt(entity.getCreatedAt())
                .deliveredAt(entity.getDeliveredAt())
                .progressPercentage(progress)
                .paymentResponsibility(entity.getPaymentResponsibility().name())
                .senderId(entity.getSender().getId())
                .receiverId(entity.getReceiverId())
//                .strategyId(entity.getFeeCalcStrategyUsedId())
                .build();
    }

}
