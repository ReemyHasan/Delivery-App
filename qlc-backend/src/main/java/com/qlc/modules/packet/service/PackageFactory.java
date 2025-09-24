package com.qlc.modules.packet.service;

import com.qlc.general.enums.*;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.dto.request.CreatePackageRequest;
import com.qlc.modules.packet.dto.request.PackageDimensionAware;
import com.qlc.modules.packet.dto.response.PackageContext;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import com.qlc.modules.warehouse.model.Warehouse;
import org.springframework.stereotype.Component;

import static com.qlc.general.utils.PublicFunctions.safeFloat;

@Component
public class PackageFactory {

    private final ReferenceResolver referenceResolver;

    public PackageFactory(ReferenceResolver referenceResolver) {
        this.referenceResolver = referenceResolver;
    }

    public PackageEntity createFromRequest(
            CreatePackageRequest request,
            Client sender,
            Client receiver,
            String trackingNumber,
            String barcodePath,
            PackageContext context
    ) {

        return PackageEntity.builder()
                .name(request.getName())
                .trackingNumber(trackingNumber)
                .barcodeImagePath(barcodePath)
                .deliveryType(DeliveryType.valueOf(request.getDeliveryType()))
                .transportMode(TransportMode.valueOf(request.getTransportMode()))
                .packageShape(PackageShape.valueOf(request.getPackageShape()))
                .height(safeFloat(request.getHeight()))
                .width(safeFloat(request.getWidth()))
                .length(safeFloat(request.getLength()))
                .radius(safeFloat(request.getRadius()))
                .weight(safeFloat(request.getWeight()))
                .size(context.getSize())
                .extraDistance(context.getDistance())

                .originGovernorate(referenceResolver.resolve(Governorate.class, request.getOriginGovernorateId()))
                .originCity(referenceResolver.resolve(City.class, request.getOriginCityId()))
                .originWarehouse(referenceResolver.resolve(Warehouse.class, request.getOriginWarehouseId()))

                .destinationGovernorate(referenceResolver.resolve(Governorate.class, request.getDestinationGovernorateId()))
                .destinationCity(referenceResolver.resolve(City.class, request.getDestinationCityId()))
                .destinationWarehouse(referenceResolver.resolve(Warehouse.class, request.getDestinationWarehouseId()))

                .senderMobile(request.getSenderMobile())
                .senderFullName(sender.getFullName())
                .senderNationalId(sender.getNationalId())
                .receiverMobile(request.getReceiverMobile())
                .receiverFullName(request.getReceiverFullName())
                .lastDestinationLatitude(context.getDestLat())
                .lastDestinationLongitude(context.getDestLon())
                .pickupLatitude(context.getPickupLat())
                .pickupLongitude(context.getPickupLon())

                .paymentMethod(referenceResolver.resolve(PaymentMethod.class, request.getPaymentMethodId()))
                .receiverId((receiver != null) ? receiver.getId() : null)
                .assignedDriver(
                        (request.getAssignedDriverId() != null) ? referenceResolver.resolve(Employee.class, request.getAssignedDriverId()) : null
                )


                .estimatedFee(context.getBill().getTotal())
                .baseFee(context.getBill().getBaseFee())
                .extraDistanceFee(context.getBill().getExtraDistanceFee())
                .billableFee(context.getBill().getBillableFee())
                .discount(context.getBill().getDiscount())
                .feeCalcStrategyUsedId(context.getBill().getStrategyId())

                .sender(sender)
                .deliveryStatus(DeliveryStatus.PENDING)
                .locationStatus(LocationStatus.AT_SOURCE_LOCATION)
                .paymentStatus(PaymentStatus.UNPAID)
                .senderVerified(false)
                .senderAddress(request.getSenderAddress())
                .receiverAddress(request.getReceiverAddress())
                .paymentResponsibility(PaymentResponsibility.valueOf(request.getPaymentResponsibility()))
                .paymentApproval(false)
                .build();
    }


    public PackageEntity updateFromRequest(
            CreatePackageRequest request,
            Client sender,
            Client receiver,
            PackageContext context,
            PackageEntity pkg
    ) {

        pkg.setName(request.getName());
        pkg.setReceiverMobile(request.getReceiverMobile());
        pkg.setSenderMobile(request.getSenderMobile());
        pkg.setPickupLatitude(context.getPickupLat());
        pkg.setPickupLongitude(context.getPickupLon());
        pkg.setLastDestinationLatitude(context.getDestLat());
        pkg.setLastDestinationLongitude(context.getDestLon());
        pkg.setHeight(safeFloat(request.getHeight()));
        pkg.setWidth(safeFloat(request.getWidth()));
        pkg.setLength(safeFloat(request.getLength()));
        pkg.setRadius(safeFloat(request.getRadius()));
        pkg.setWeight(safeFloat(request.getWeight()));
        pkg.setSize(context.getSize());
        pkg.setEstimatedFee(context.getBill().getTotal());
        pkg.setBaseFee(context.getBill().getBaseFee());
        pkg.setExtraDistanceFee(context.getBill().getExtraDistanceFee());
        pkg.setExtraDistance(context.getDistance());
        pkg.setBillableFee(context.getBill().getBillableFee());
        pkg.setDiscount(context.getBill().getDiscount());
        pkg.setFeeCalcStrategyUsedId(context.getBill().getStrategyId());
        pkg.setDeliveryType(DeliveryType.valueOf(request.getDeliveryType()));
        pkg.setPackageShape(PackageShape.valueOf(request.getPackageShape()));
        pkg.setTransportMode(TransportMode.valueOf(request.getTransportMode()));

        pkg.setOriginGovernorate(referenceResolver.resolve(Governorate.class, request.getOriginGovernorateId()));
        pkg.setOriginCity(referenceResolver.resolve(City.class, request.getOriginCityId()));
        pkg.setOriginWarehouse(referenceResolver.resolve(Warehouse.class, request.getOriginWarehouseId()));



        pkg.setDestinationGovernorate(referenceResolver.resolve(Governorate.class, request.getDestinationGovernorateId()));
        pkg.setDestinationCity(referenceResolver.resolve(City.class, request.getDestinationCityId()));
        pkg.setDestinationWarehouse(referenceResolver.resolve(Warehouse.class, request.getDestinationWarehouseId()));
        pkg.setPaymentMethod(referenceResolver.resolve(PaymentMethod.class, request.getPaymentMethodId()));
        pkg.setReceiverId((receiver != null) ? receiver.getId() : null);
        pkg.setReceiverFullName(request.getReceiverFullName());
        pkg.setSenderAddress(request.getSenderAddress());
        pkg.setReceiverAddress(request.getReceiverAddress());

        pkg.setPaymentResponsibility(PaymentResponsibility.valueOf(request.getPaymentResponsibility()));


        if (request.getAssignedDriverId() != null) {
            pkg.setAssignedDriver(referenceResolver.resolve(Employee.class, request.getAssignedDriverId()));
        }

        return pkg;

    }



    public PackageEntity updateFromRequest(
            PackageDimensionAware request,
            PackageContext context,
            PackageEntity pkg
    ) {


        pkg.setHeight(safeFloat(request.getHeight()));
        pkg.setWidth(safeFloat(request.getWidth()));
        pkg.setLength(safeFloat(request.getLength()));
        pkg.setRadius(safeFloat(request.getRadius()));
        pkg.setWeight(safeFloat(request.getWeight()));
        pkg.setSize(context.getSize());
        pkg.setEstimatedFee(context.getBill().getTotal());
        pkg.setBaseFee(context.getBill().getBaseFee());
        pkg.setExtraDistanceFee(context.getBill().getExtraDistanceFee());
        pkg.setExtraDistance(context.getDistance());
        pkg.setBillableFee(context.getBill().getBillableFee());
        pkg.setDiscount(context.getBill().getDiscount());
        pkg.setFeeCalcStrategyUsedId(context.getBill().getStrategyId());
        pkg.setPackageShape(PackageShape.valueOf(request.getPackageShape()));

        return pkg;

    }

}

