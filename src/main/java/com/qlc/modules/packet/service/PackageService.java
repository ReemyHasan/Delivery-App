package com.qlc.modules.packet.service;


import com.qlc.general.enums.*;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.BarcodeGenerator;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.modules.packet.dto.request.CreatePackageRequest;
import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.service.FeeCalculatorService;
import com.qlc.modules.payment.service.PaymentService;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import com.qlc.modules.shared.service.ResourcesService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

import static com.qlc.general.utils.PublicFunctions.getMessage;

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

    @Transactional
    public PackageDTO createPackage(CreatePackageRequest request, String token) throws BadRequestException {

        GovernorateDTO originGov = resourcesService.validateGovernorate(request.getOriginGovernorateId());
        GovernorateDTO destGov = resourcesService.validateGovernorate(request.getDestinationGovernorateId());


        Long senderId = jwtService.extractID(token, UserType.CLIENT);

        Client receiver = clientService.findByPhoneNumberAcceptNull(request.getReceiverMobile());


        City originCity = resourcesService.validateCityBelongsToGovernorate(request.getOriginCityId(), request.getOriginGovernorateId());
        City destCity = resourcesService.validateCityBelongsToGovernorate(request.getDestinationCityId(), request.getDestinationGovernorateId());

        PaymentMethodDTO paymentMethod = paymentService.validateActivePaymentMethod(request.getPaymentMethodId());


        double distance = 0;

        PackageBillDTO bill = feeCalculatorService.calculateTotalBill(
                request.getOriginGovernorateId(),               // fromGovernorateId
                request.getDestinationGovernorateId(),               // toGovernorateId
                calculatePackageSize(request),          // size in cm³
                request.getWeight(),              // weight in kg
                0,             // actual distance in km
                request.getDeliveryType()    // delivery type
        );

//        String trackingNumber = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        String base = String.format("%012d", new Random().nextInt(1_000_000_000));
        String checkDigit = calculateCheckDigit(base);
        String trackingNumber = base + checkDigit;
        String barcodePath = null;
        try {
            System.out.println("trackingNumber: "+trackingNumber);
            byte[] barcodeBytes = BarcodeGenerator.generateBarcode(trackingNumber);
            barcodePath = mediaService.writeImageFromBytes("barcodes",trackingNumber, barcodeBytes);
        } catch (Exception e) {
            log.error("Failed to generate barcode image", e);

            throw new BadRequestException(getMessage("failed_generate_barcode_image"));
        }

        PackageEntity pkg = PackageEntity.builder()
                .trackingNumber(trackingNumber)
                .barcodeImagePath(barcodePath)
                .deliveryType(DeliveryType.valueOf(request.getDeliveryType()))
                .packageShape(PackageShape.valueOf(request.getPackageShape()))
                .height(request.getHeight())
                .width(request.getWidth())
                .length(request.getLength())
                .radius(request.getRadius())
                .weight(request.getWeight())
                .originGovernorate(referenceResolver.resolve(Governorate.class,originGov.getId()))
                .originCity(referenceResolver.resolve(City.class,originCity.getId()))
                .destinationGovernorate(referenceResolver.resolve(Governorate.class,destGov.getId()))
                .destinationCity(referenceResolver.resolve(City.class,destCity.getId()))
                .senderMobile(request.getSenderMobile())
                .senderNationalId(request.getSenderNationalId())
                .receiverMobile(request.getReceiverMobile())
                .lastDestinationLatitude(request.getLastDestinationLatitude())
                .lastDestinationLongitude(request.getLastDestinationLongitude())
                .paymentMethodId(paymentMethod.getId())
                .senderId((receiver != null) ? receiver.getId() : null)
                .estimatedFee(bill.getTotal())
                .baseFee(bill.getBaseFee())
                .extraDistanceFee(bill.getExtraDistanceFee())
                .billableFee(bill.getBillableFee())
                .discount(bill.getDiscount())
                .feeCalcStrategyUsedId(bill.getStrategyId())

                .senderId(senderId)
                .deliveryStatus(DeliveryStatus.CREATED)
                .locationStatus(LocationStatus.AT_SENDER_LOCATION)
                .paymentStatus(PaymentStatus.UNPAID)
                .build();

        packageRepository.save(pkg);
        return packageMapper.toDto(pkg);
    }

    private String calculateCheckDigit(String code12) {
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = code12.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int mod = sum % 10;
        return mod == 0 ? "0" : String.valueOf(10 - mod);
    }

    private double calculatePackageSize(CreatePackageRequest request) {
        return switch (PackageShape.valueOf(request.getPackageShape())) {
            case BOX -> request.getHeight() * request.getWidth() * request.getLength();
            case CYLINDRICAL -> Math.PI * Math.pow(request.getRadius(), 2) * request.getHeight();
            default -> throw new IllegalArgumentException("Unsupported package shape");
        };
    }

}
