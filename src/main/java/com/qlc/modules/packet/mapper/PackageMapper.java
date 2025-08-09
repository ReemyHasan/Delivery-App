package com.qlc.modules.packet.mapper;


import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.shared.mapper.CityMapper;
import com.qlc.modules.shared.mapper.GovernorateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PackageMapper {
    private final MediaService mediaService;

    public PackageDTO toDto(PackageEntity entity) {
        if (entity == null) return null;

        return PackageDTO.builder()
                .id(entity.getId())
                .trackingNumber(entity.getTrackingNumber())
                .barcodeImagePath(mediaService.getPublicUrl(entity.getBarcodeImagePath()))
                .deliveryType(entity.getDeliveryType().name())
                .packageShape(entity.getPackageShape().name())
                .height(entity.getHeight())
                .width(entity.getWidth())
                .length(entity.getLength())
                .radius(entity.getRadius())
                .weight(entity.getWeight())
                .originGovernorate(GovernorateMapper.toDto(entity.getOriginGovernorate()))
                .originCity(CityMapper.toDto(entity.getOriginCity()))
                .destinationGovernorate(GovernorateMapper.toDto(entity.getDestinationGovernorate()))
                .destinationCity(CityMapper.toDto(entity.getDestinationCity()))
                .senderMobile(entity.getSenderMobile())
                .senderNationalId(entity.getSenderNationalId())
                .receiverMobile(entity.getReceiverMobile())
                .receiverId(entity.getReceiverId())
                .lastDestinationLatitude(entity.getLastDestinationLatitude())
                .lastDestinationLongitude(entity.getLastDestinationLongitude())
                .paymentMethodId(entity.getPaymentMethodId())
                .estimatedFee(entity.getEstimatedFee())
                .baseFee(entity.getBaseFee())
                .extraDistanceFee(entity.getExtraDistanceFee())
                .billableFee(entity.getBillableFee())
                .discount(entity.getDiscount())
                .strategyId(entity.getFeeCalcStrategyUsedId())
                .build();
    }
}
