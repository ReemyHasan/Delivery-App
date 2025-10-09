package com.employee.modules.packet.mapper;


import com.employee.general.enums.DeliveryStatus;
import com.employee.infrastructure.service.MediaService;
import com.employee.modules.packet.dto.response.PackageDTO;
import com.employee.modules.packet.dto.response.WarehouseResponse;
import com.employee.modules.packet.dto.response.WarehouseResponseImpl;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.payment.mapper.PaymentMethodMapper;
import com.employee.modules.shared.mapper.CityMapper;
import com.employee.modules.shared.mapper.GovernorateMapper;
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
        if (entity.getDeliveryStatus() == DeliveryStatus.IN_TRANSIT && entity.getLocationStatus() != null) {
            progress = entity.getLocationStatus().getProgress();
        }

        WarehouseResponse fromWarehouse = entity.getOriginWarehouse() != null
                ? new WarehouseResponseImpl(entity.getOriginWarehouse().getId(),
                entity.getOriginWarehouse().getName(),
                entity.getOriginWarehouse().getCode(),
                entity.getOriginWarehouse().getAddress(),
                entity.getOriginWarehouse().getLongitude(),
                entity.getOriginWarehouse().getLatitude(),
                entity.getOriginWarehouse().getType().name())
                : null;
        WarehouseResponse toWarehouse = entity.getDestinationWarehouse() != null
                ? new WarehouseResponseImpl(entity.getDestinationWarehouse().getId(),
                entity.getDestinationWarehouse().getName(),
                entity.getDestinationWarehouse().getCode(),
                entity.getDestinationWarehouse().getAddress(),
                entity.getDestinationWarehouse().getLongitude(),
                entity.getDestinationWarehouse().getLatitude(),
                entity.getDestinationWarehouse().getType().name())
                : null;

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
                .originWarehouse(fromWarehouse)
                .destinationWarehouse(toWarehouse)
                .clientProfileReviewStatus(entity.getSender().getProfileReviewStatus())
//                .strategyId(entity.getFeeCalcStrategyUsedId())
                .build();
    }

}
