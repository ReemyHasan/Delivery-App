package com.qlc.modules.packet.service;


import com.qlc.general.enums.*;
import com.qlc.general.records.ShapeParams;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.general.utils.GeoUtils;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.BarcodeGenerator;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.modules.packet.dto.request.*;
import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.dto.response.PackageSummaryRecord;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.CustomPackageRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.payment.service.FeeCalculatorService;
import com.qlc.modules.payment.service.PaymentService;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import com.qlc.modules.shared.service.ResourcesService;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.service.WarehouseService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.qlc.general.utils.PublicFunctions.getMessage;
import static com.qlc.infrastructure.service.BarcodeGenerator.calculateCheckDigit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PackageService {

    private final ResourcesService resourcesService;
    private final PaymentService paymentService;
    private final PackageRepository packageRepository;
    private final JwtService jwtService;
    private final ClientDetailsService clientService;
    private final ReferenceResolver referenceResolver;
    private final FeeCalculatorService feeCalculatorService;
    private final PackageMapper packageMapper;
    private final MediaService mediaService;
    private final CustomPackageRepository customPackageRepository;
    private final WarehouseService warehouseService;

//    @Transactional
//    public PackageDTO createGuestPackage(GuestCreatePackageRequest request) throws BadRequestException {
//        // 1- Validate receiver
//        Client receiver = clientService.findByPhoneNumberAcceptNull(request.getReceiverMobile());
//        if (request.getSenderMobile().equals(request.getReceiverMobile())) {
//            throw new BadRequestException(getMessage("cannot_send_package_to_your_mobile"));
//        }
//
//        // 2- Validate location/payment
//        validateLocationAndPayment(request);
//
//        // 3- distance --TO DO---
//        BigDecimal pickupLat = request.getPickupLatitude() != null ? request.getPickupLatitude() : randomLat();
//        BigDecimal pickupLon = request.getPickupLongitude() != null ? request.getPickupLongitude() : randomLon();
//        BigDecimal destLat = request.getLastDestinationLatitude() != null ? request.getLastDestinationLatitude() : randomLat();
//        BigDecimal destLon = request.getLastDestinationLongitude() != null ? request.getLastDestinationLongitude() : randomLon();
//
//        double distance = 0;
//
//        // 4- Bill
//        double packageSize = calculatePackageSize(request);
//        PackageBillDTO bill = calculateBill(request, packageSize, distance);
//
//        // 5- Tracking number + barcode
//        String trackingNumber = generateTrackingNumber();
//        String barcodePath = generateBarcodeImage(trackingNumber);
//
//        // 6- Persist
//        PackageEntity pkg = PackageEntity.builder()
//                .trackingNumber(trackingNumber)
//                .barcodeImagePath(barcodePath)
//                .deliveryType(DeliveryType.valueOf(request.getDeliveryType()))
//                .transportMode(TransportMode.valueOf(request.getTransportMode()))
//                .packageShape(PackageShape.valueOf(request.getPackageShape()))
//                .height(request.getHeight())
//                .width(request.getWidth())
//                .length(request.getLength())
//                .radius(request.getRadius())
//                .weight(request.getWeight())
//                .size(packageSize)
//                .originGovernorate(referenceResolver.resolve(Governorate.class, request.getOriginGovernorateId()))
//                .originCity(referenceResolver.resolve(City.class, request.getOriginCityId()))
//                .destinationGovernorate(referenceResolver.resolve(Governorate.class, request.getDestinationGovernorateId()))
//                .destinationCity(referenceResolver.resolve(City.class, request.getDestinationCityId()))
//                .senderMobile(request.getSenderMobile())
//                .senderNationalId(request.getSenderNationalId())
//                .receiverMobile(request.getReceiverMobile())
//                .lastDestinationLatitude(destLat)
//                .lastDestinationLongitude(destLon)
//                .pickupLatitude(pickupLat)
//                .pickupLongitude(pickupLon)
//                .paymentMethod(referenceResolver.resolve(PaymentMethod.class, request.getPaymentMethodId()))
//                .receiverId((receiver != null) ? receiver.getId() : null)
//                .estimatedFee(bill.getTotal())
//                .baseFee(bill.getBaseFee())
//                .extraDistanceFee(bill.getExtraDistanceFee())
//                .billableFee(bill.getBillableFee())
//                .discount(bill.getDiscount())
//                .feeCalcStrategyUsedId(bill.getStrategyId())
//                .deliveryStatus(DeliveryStatus.CREATED)
//                .locationStatus(LocationStatus.AT_SOURCE_LOCATION)
//                .paymentStatus(PaymentStatus.UNPAID)
//                .senderVerified(false)
//                .build();
//
//        packageRepository.save(pkg);
//        return packageMapper.toDto(pkg);
//    }

    /// ////////////////////////////////////////////////////////////////////////
    public PackageBillDTO simulatePackageCreation(SimulatePackageRequest request, String token) throws BadRequestException {
        validateLocationAndPayment(request);

        double packageSize = calculatePackageSize(request);


        Warehouse originWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getOriginWarehouseId(),
                request.getOriginCityId(),
                request.getOriginGovernorateId()
        );
        Warehouse destWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getDestinationWarehouseId(),
                request.getDestinationCityId(),
                request.getDestinationGovernorateId()
        );


        // 3- distance --TO DO---
        double pickupLat = request.getPickupLatitude() != null ?request.getPickupLatitude() : originWarehouse.getLatitude();
        double pickupLon = request.getPickupLongitude()!= null?request.getPickupLongitude() : originWarehouse.getLongitude();
        double destLat = request.getLastDestinationLatitude()!= null? request.getLastDestinationLatitude() : destWarehouse.getLatitude();
        double destLon = request.getLastDestinationLongitude()!= null?request.getLastDestinationLongitude() : originWarehouse.getLongitude();


        double distance = 0;
        if (request.getDeliveryType().equals(DeliveryType.DOOR_TO_DOOR.name())){
            // Distance calculations
            double distancePickupToWarehouse = GeoUtils.calculateDistance(
                    pickupLat, pickupLon,
                    originWarehouse.getLatitude(), originWarehouse.getLongitude()
            );

            double distanceWarehouseToDest = GeoUtils.calculateDistance(
                    destWarehouse.getLatitude(), destWarehouse.getLongitude(),
                    destLat, destLon
            );
            distance = distancePickupToWarehouse + distanceWarehouseToDest;

        }else if(request.getDeliveryType().equals(DeliveryType.SENDER_TO_DOOR.name())){
            // Distance calculations

            distance = GeoUtils.calculateDistance(
                    pickupLat, pickupLon,
                    originWarehouse.getLatitude(), originWarehouse.getLongitude()
            );


        }else if(request.getDeliveryType().equals(DeliveryType.RECEIVER_TO_DOOR.name())){

            distance = GeoUtils.calculateDistance(
                    destWarehouse.getLatitude(), destWarehouse.getLongitude(),
                    destLat, destLon
            );

        }

        System.out.println("distance: "+ distance);
        return calculateBill(request, packageSize, distance);
    }

    @Transactional
    public PackageDTO createPackage(CreatePackageRequest request, String token) throws BadRequestException {
        // 1- validate sender and receiver
        String senderMobileNumber = jwtService.extractPhoneNumber(token, UserType.CLIENT);
        Client sender = clientService.findByPhoneNumberAcceptNull(senderMobileNumber);
        Client receiver = clientService.findByPhoneNumberAcceptNull(request.getReceiverMobile());
        if (senderMobileNumber.equals(request.getReceiverMobile())) {
            throw new BadRequestException(getMessage("cannot_send_package_to_your_mobile"));

        }
        // 2- location validation
        validateLocationAndPayment(request);




        Warehouse originWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getOriginWarehouseId(),
                request.getOriginCityId(),
                request.getOriginGovernorateId()
        );
        Warehouse destWarehouse = warehouseService.validateWarehouseBelongsToLocation(
                request.getDestinationWarehouseId(),
                request.getDestinationCityId(),
                request.getDestinationGovernorateId()
        );


        // 3- distance --TO DO---
        double pickupLat = request.getPickupLatitude() != null ?request.getPickupLatitude() : originWarehouse.getLatitude();
        double pickupLon = request.getPickupLongitude()!= null?request.getPickupLongitude() : originWarehouse.getLongitude();
        double destLat = request.getLastDestinationLatitude()!= null? request.getLastDestinationLatitude() : destWarehouse.getLatitude();
        double destLon = request.getLastDestinationLongitude()!= null?request.getLastDestinationLongitude() : originWarehouse.getLongitude();

        double distance = 0;
        if (request.getDeliveryType().equals(DeliveryType.DOOR_TO_DOOR.name())){
            // Distance calculations
            double distancePickupToWarehouse = GeoUtils.calculateDistance(
                    pickupLat, pickupLon,
                    originWarehouse.getLatitude(), originWarehouse.getLongitude()
            );

            double distanceWarehouseToDest = GeoUtils.calculateDistance(
                    destWarehouse.getLatitude(), destWarehouse.getLongitude(),
                    destLat, destLon
            );
            distance = distancePickupToWarehouse + distanceWarehouseToDest;

        }else if(request.getDeliveryType().equals(DeliveryType.SENDER_TO_DOOR.name())){
            // Distance calculations

            distance = GeoUtils.calculateDistance(
                    pickupLat, pickupLon,
                    originWarehouse.getLatitude(), originWarehouse.getLongitude()
            );


        }else if(request.getDeliveryType().equals(DeliveryType.RECEIVER_TO_DOOR.name())){

            distance = GeoUtils.calculateDistance(
                    destWarehouse.getLatitude(), destWarehouse.getLongitude(),
                    destLat, destLon
            );

        }


        // 4- bill
        double packageSize = calculatePackageSize(request);
        PackageBillDTO bill = calculateBill(request, packageSize, distance);

        // 5- generating barcode
        String trackingNumber = generateTrackingNumber();
        String barcodePath = generateBarcodeImage(trackingNumber);


        PackageEntity pkg = PackageEntity.builder()
                .trackingNumber(trackingNumber)
                .barcodeImagePath(barcodePath)
                .deliveryType(DeliveryType.valueOf(request.getDeliveryType()))
                .transportMode(TransportMode.valueOf(request.getTransportMode()))
                .packageShape(PackageShape.valueOf(request.getPackageShape()))
                .height(request.getHeight())
                .width(request.getWidth())
                .length(request.getLength())
                .radius(request.getRadius())
                .weight(request.getWeight())
                .size(packageSize)

                .originGovernorate(referenceResolver.resolve(Governorate.class, request.getOriginGovernorateId()))
                .originCity(referenceResolver.resolve(City.class, request.getOriginCityId()))
                .originWarehouse(referenceResolver.resolve(Warehouse.class, request.getOriginWarehouseId()))

                .destinationGovernorate(referenceResolver.resolve(Governorate.class, request.getDestinationGovernorateId()))
                .destinationCity(referenceResolver.resolve(City.class, request.getDestinationCityId()))
                .destinationWarehouse(referenceResolver.resolve(Warehouse.class, request.getDestinationWarehouseId()))

                .senderMobile(sender.getPhoneNumber())
                .senderNationalId(sender.getNationalId())
                .receiverMobile(request.getReceiverMobile())
                .lastDestinationLatitude(destLat)
                .lastDestinationLongitude(destLon)
                .pickupLatitude(pickupLat)
                .pickupLongitude(pickupLon)

                .paymentMethod(referenceResolver.resolve(PaymentMethod.class, request.getPaymentMethodId()))
                .receiverId((receiver != null) ? receiver.getId() : null)
                .estimatedFee(bill.getTotal())
                .baseFee(bill.getBaseFee())
                .extraDistanceFee(bill.getExtraDistanceFee())
                .billableFee(bill.getBillableFee())
                .discount(bill.getDiscount())
                .feeCalcStrategyUsedId(bill.getStrategyId())

                .senderId(sender.getId())
                .deliveryStatus(DeliveryStatus.CREATED)
                .locationStatus(LocationStatus.AT_SOURCE_LOCATION)
                .paymentStatus(PaymentStatus.UNPAID)
                .senderVerified(false)
                .build();

        packageRepository.save(pkg);
        return packageMapper.toDto(pkg);
    }


    private String generateTrackingNumber() {
//        String trackingNumber = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        String base = String.format("%012d", new Random().nextInt(1_000_000_000));
        String checkDigit = calculateCheckDigit(base);
        return base + checkDigit;
    }

    private String generateBarcodeImage(String trackingNumber) throws BadRequestException {
        try {
            byte[] barcodeBytes = BarcodeGenerator.generateBarcode(trackingNumber);
            return mediaService.writeImageFromBytes("barcodes", trackingNumber, barcodeBytes);
        } catch (Exception e) {
            log.error("Failed to generate barcode image", e);
            throw new BadRequestException(getMessage("failed_generate_barcode_image"));
        }
    }

    private void validateLocationAndPayment(BasePackageRequest request) {
        resourcesService.validateGovernorate(request.getOriginGovernorateId());
        resourcesService.validateGovernorate(request.getDestinationGovernorateId());
        resourcesService.validateCityBelongsToGovernorate(request.getOriginCityId(), request.getOriginGovernorateId());
        resourcesService.validateCityBelongsToGovernorate(request.getDestinationCityId(), request.getDestinationGovernorateId());

        paymentService.validateActivePaymentMethod(request.getPaymentMethodId());
    }


    private PackageBillDTO calculateBill(BasePackageRequest request, double packageSize, double distance) throws BadRequestException {
        return feeCalculatorService.calculateTotalBill(
                request.getOriginGovernorateId(),
                request.getDestinationGovernorateId(),
                packageSize,
                request.getWeight(),
                distance,
                request.getTransportMode(),
                request.getDeliveryType()
        );
    }

    private double calculatePackageSize(BasePackageRequest request) {
        Map<String, Double> params = new HashMap<>();
        params.put("height", Double.valueOf(request.getHeight()));
        params.put("width", Double.valueOf(request.getWidth()));
        params.put("length", Double.valueOf(request.getLength()));
        params.put("radius", Double.valueOf(request.getRadius()));

        ShapeParams shapeParams = new ShapeParams(params);
        PackageShape shape = PackageShape.valueOf(request.getPackageShape());
        return shape.calculateSize(shapeParams);
    }

    public Page<PackageSummaryRecord> getMySendingPackages(FilterPackagesList filters, String token, Pageable pageable) {

        String mobile = jwtService.extractPhoneNumber(token, UserType.CLIENT);

        Specification<PackageEntity> base = GenericSpecification.equalsIgnoreNull("senderMobile",mobile);
        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);

    }


    public Page<PackageSummaryRecord> getMyReceivedPackages(FilterPackagesList filters, String token, Pageable pageable) {

        String mobile = jwtService.extractPhoneNumber(token, UserType.CLIENT);

        Specification<PackageEntity> base = GenericSpecification.equalsIgnoreNull("receiverMobile",mobile);
        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);
    }
}
