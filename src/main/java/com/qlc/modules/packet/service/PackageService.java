package com.qlc.modules.packet.service;


import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.PackageShape;
import com.qlc.general.enums.UserType;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.JwtService;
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
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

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

        PackageEntity pkg = PackageEntity.builder()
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
                .build();

        packageRepository.save(pkg);
        return PackageMapper.toDto(pkg);
    }

    private double calculatePackageSize(CreatePackageRequest request) {
        return switch (PackageShape.valueOf(request.getPackageShape())) {
            case BOX -> request.getHeight() * request.getWidth() * request.getLength();
            case CYLINDRICAL -> Math.PI * Math.pow(request.getRadius(), 2) * request.getHeight();
            default -> throw new IllegalArgumentException("Unsupported package shape");
        };
    }

}
