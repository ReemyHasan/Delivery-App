package com.employee.modules.packet.service;

import com.employee.general.enums.DeliveryType;
import com.employee.general.enums.PackageShape;
import com.employee.general.enums.WarehouseType;
import com.employee.general.exception.CustomException;
import com.employee.general.records.ShapeParams;
import com.employee.general.utils.GeoUtils;
import com.employee.modules.packet.dto.request.BasePackageRequest;
import com.employee.modules.packet.dto.request.CheckPackageBillRequest;
import com.employee.modules.packet.dto.request.CreatePackageRequest;
import com.employee.modules.packet.dto.request.PackageDimensionAware;
import com.employee.modules.packet.dto.response.PackageBillDTO;
import com.employee.modules.packet.dto.response.PackageContext;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.payment.service.FeeCalculatorService;
import com.employee.modules.payment.service.PaymentService;
import com.employee.modules.shared.service.ResourcesService;
import com.employee.modules.warehouse.model.Warehouse;
import com.employee.modules.warehouse.service.SearchClosestService;
import com.employee.modules.warehouse.service.WarehouseService;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static com.employee.general.utils.PublicFunctions.getMessage;
import static com.employee.general.utils.PublicFunctions.toDouble;

@Service
public class PackagePreparationService {

    private final WarehouseService warehouseService;
    private final FeeCalculatorService feeCalculatorService;

    private final ResourcesService resourcesService;
    private final PaymentService paymentService;
    private final SearchClosestService searchClosestService;

    public PackagePreparationService(WarehouseService warehouseService,
                                     FeeCalculatorService feeCalculatorService,
                                     ResourcesService resourcesService,
                                     PaymentService paymentService,
                                     SearchClosestService searchClosestService) {
        this.warehouseService = warehouseService;
        this.feeCalculatorService = feeCalculatorService;
        this.resourcesService = resourcesService;
        this.paymentService = paymentService;
        this.searchClosestService = searchClosestService;

    }

    public PackageContext prepareContext(CreatePackageRequest request) throws BadRequestException {
        paymentService.validateActivePaymentMethod(request.getPaymentMethodId());

        assignMissingWarehouses(request);
//        assignDriverIfNeeded(request);

        Warehouse originWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getOriginWarehouseId(),
                request.getOriginCityId(),
                request.getOriginGovernorateId()
        );

        Warehouse destinationWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getDestinationWarehouseId(),
                request.getDestinationCityId(),
                request.getDestinationGovernorateId()
        );

        if(originWarehouse.getType().equals(WarehouseType.MAIN_HUB) | destinationWarehouse.getType().equals(WarehouseType.MAIN_HUB)  ){
            throw new CustomException(getMessage("warehouse_not_allowed"));
        }

        return buildContext(request, originWarehouse, destinationWarehouse);
    }

    public PackageContext prepareContext(CheckPackageBillRequest request) throws BadRequestException {

        assignMissingWarehouses(request);

        Warehouse originWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getOriginWarehouseId(),
                request.getOriginCityId(),
                request.getOriginGovernorateId()
        );

        Warehouse destinationWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getDestinationWarehouseId(),
                request.getDestinationCityId(),
                request.getDestinationGovernorateId()
        );

        if(originWarehouse.getType().equals(WarehouseType.MAIN_HUB) || destinationWarehouse.getType().equals(WarehouseType.MAIN_HUB)  ){
            throw new CustomException(getMessage("warehouse_not_allowed"));
        }

        return buildContext(request, originWarehouse, destinationWarehouse);

     }

    public PackageContext prepareContext(PackageDimensionAware request, PackageEntity packageEntity) throws BadRequestException {

        return buildContext(request, packageEntity);

    }

    private PackageContext buildContext(BasePackageRequest request,
                                        Warehouse origin,
                                        Warehouse destination) throws BadRequestException {

        boolean isSenderDoor = request.getDeliveryType().equals(DeliveryType.DOOR_TO_DOOR.name()) || request.getDeliveryType().equals(DeliveryType.SENDER_TO_DOOR.name());
        boolean isReceiverDoor = request.getDeliveryType().equals(DeliveryType.DOOR_TO_DOOR.name()) || request.getDeliveryType().equals(DeliveryType.RECEIVER_TO_DOOR.name());

        if(!isSenderDoor){
            request.setPickupLatitude(null);
            request.setPickupLongitude(null);
        }
        if(!isReceiverDoor){
            request.setLastDestinationLatitude(null);
            request.setLastDestinationLongitude(null);
        }
        validateLocation(request);

        double pickupLat = request.getPickupLatitude() != null
                ? request.getPickupLatitude()
                : origin != null ? origin.getLatitude() : 0.0;

        double pickupLon = request.getPickupLongitude() != null
                ? request.getPickupLongitude()
                : origin != null ? origin.getLongitude() : 0.0;

        double destLat = request.getLastDestinationLatitude() != null
                ? request.getLastDestinationLatitude()
                : destination != null ? destination.getLatitude() : 0.0;

        double destLon = request.getLastDestinationLongitude() != null
                ? request.getLastDestinationLongitude()
                : destination != null ? destination.getLongitude() : 0.0;

        double distance = calculateDistance(request.getDeliveryType(), pickupLat, pickupLon, origin, destination, destLat, destLon);


        double size = calculatePackageSize(request);

        PackageBillDTO bill = feeCalculatorService.calculateTotalBill(
                request.getOriginGovernorateId(),
                request.getDestinationGovernorateId(),
                size,
                request.getWeight(),
                distance,
                request.getTransportMode(),
                request.getDeliveryType()
        );

        return PackageContext.builder()
                .originWarehouse(origin)
                .destinationWarehouse(destination)
                .pickupLat(pickupLat)
                .pickupLon(pickupLon)
                .destLat(destLat)
                .destLon(destLon)
                .distance(distance)
                .size(size)
                .bill(bill)
                .build();
    }


    private PackageContext buildContext(PackageDimensionAware request,
                                        PackageEntity packageEntity) throws BadRequestException {


        double distance = packageEntity.getExtraDistance();


        double size = calculatePackageSize(request);

        PackageBillDTO bill = feeCalculatorService.calculateTotalBill(
                packageEntity.getOriginGovernorate().getId(),
                packageEntity.getDestinationGovernorate().getId(),
                size,
                request.getWeight(),
                distance,
                packageEntity.getTransportMode().name(),
                packageEntity.getDeliveryType().name()
        );

        return PackageContext.builder()
                .originWarehouse(packageEntity.getOriginWarehouse())
                .destinationWarehouse(packageEntity.getDestinationWarehouse())
                .pickupLat(packageEntity.getPickupLatitude())
                .pickupLon(packageEntity.getPickupLongitude())
                .destLat(packageEntity.getLastDestinationLatitude())
                .destLon(packageEntity.getLastDestinationLatitude())
                .distance(distance)
                .size(size)
                .bill(bill)
                .build();
    }


    private double calculatePackageSize(PackageDimensionAware request) {
        Map<String, Double> params = new HashMap<>();
        params.put("height", toDouble(request.getHeight()));
        params.put("width", toDouble(request.getWidth()));
        params.put("length", toDouble(request.getLength()));
        params.put("radius", toDouble(request.getRadius()));

        ShapeParams shapeParams = new ShapeParams(params);
        PackageShape shape = PackageShape.valueOf(request.getPackageShape());
        return shape.calculateSize(shapeParams);
    }


    private double calculateDistance(String deliveryType, double pickupLat, double pickupLon, Warehouse originWarehouse,
                                     Warehouse destinationWarehouse,double destLat,double destLon) {

        double distance = 0;
        if (deliveryType.equals(DeliveryType.DOOR_TO_DOOR.name())) {
            // Distance calculations
            double distancePickupToWarehouse = GeoUtils.calculateDistance(
                    pickupLat, pickupLon,
                    originWarehouse.getLatitude(), originWarehouse.getLongitude()
            );

            double distanceWarehouseToDest = GeoUtils.calculateDistance(
                    destinationWarehouse.getLatitude(), destinationWarehouse.getLongitude(),
                    destLat, destLon
            );
            distance = distancePickupToWarehouse + distanceWarehouseToDest;

        } else if (deliveryType.equals(DeliveryType.SENDER_TO_DOOR.name())) {
            // Distance calculations

            distance = GeoUtils.calculateDistance(
                    pickupLat, pickupLon,
                    originWarehouse.getLatitude(), originWarehouse.getLongitude()
            );


        } else if (deliveryType.equals(DeliveryType.RECEIVER_TO_DOOR.name())) {

            distance = GeoUtils.calculateDistance(
                    destinationWarehouse.getLatitude(), destinationWarehouse.getLongitude(),
                    destLat, destLon
            );

        }
        System.out.println("distance: "+ distance);

        return distance;
    }

    private void validateLocation(BasePackageRequest request) {
        resourcesService.validateGovernorate(request.getOriginGovernorateId());
        resourcesService.validateGovernorate(request.getDestinationGovernorateId());
        resourcesService.validateCityBelongsToGovernorate(request.getOriginCityId(), request.getOriginGovernorateId());
        resourcesService.validateCityBelongsToGovernorate(request.getDestinationCityId(), request.getDestinationGovernorateId());

    }



    private void assignMissingWarehouses(BasePackageRequest request) {
        if (request.getOriginWarehouseId() == null) {
            request.setOriginWarehouseId(searchClosestService.findClosestPacketShopId(
                    request.getOriginGovernorateId(),
                    request.getOriginCityId(),
                    request.getPickupLatitude(),
                    request.getPickupLongitude()
            ));
        }

        if (request.getDestinationWarehouseId() == null) {
            request.setDestinationWarehouseId(searchClosestService.findClosestPacketShopId(
                    request.getDestinationGovernorateId(),
                    request.getDestinationCityId(),
                    request.getLastDestinationLatitude(),
                    request.getLastDestinationLongitude()
            ));
        }
    }

}