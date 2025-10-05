package com.employee.modules.payment.service;

import com.employee.general.exception.CustomException;
import com.employee.modules.packet.dto.response.FeeBreakdown;
import com.employee.modules.packet.dto.response.PackageBillDTO;
import com.employee.modules.payment.model.AdditionalDistanceFee;
import com.employee.modules.payment.model.PricingConfiguration;
import com.employee.modules.payment.repository.AdditionalDistanceFeeRepo;
import com.employee.modules.payment.repository.GovernorateFeeRepo;
import com.employee.modules.payment.repository.PricingConfigurationRepository;
import com.employee.modules.payment.service.PricingStrategy;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.employee.general.utils.PublicFunctions.getMessage;
@Service
public class FeeCalculatorService {

    private final GovernorateFeeRepo governorateFeeRepo;
    private final PricingConfigurationRepository pricingConfigRepo;
    private final PricingStrategyResolver strategyResolver;
    private final AdditionalDistanceFeeRepo additionalDistanceFeeRepo;

    public FeeCalculatorService(GovernorateFeeRepo governorateFeeRepo, PricingConfigurationRepository pricingConfigRepo, PricingStrategyResolver strategyResolver, AdditionalDistanceFeeRepo additionalDistanceFeeRepo) {
        this.governorateFeeRepo = governorateFeeRepo;
        this.pricingConfigRepo = pricingConfigRepo;
        this.strategyResolver = strategyResolver;
        this.additionalDistanceFeeRepo = additionalDistanceFeeRepo;
    }

    public PackageBillDTO calculateTotalBill(Long fromGovernorateId,
                                     Long toGovernorateId,
                                     double size,
                                     double weight,
                                     double distance, String transportationMode,
                                     String deliveryType) throws BadRequestException {

        PricingConfiguration config = pricingConfigRepo.findFirstByIsActiveTrueOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException(getMessage("no_active_pricing_configuration_found")));

        String strategyName = config.getStrategy();
        PricingStrategy strategy = strategyResolver.resolve(strategyName);

        List<FeeBreakdown> breakdowns = new ArrayList<>();

        double billableFee = strategy.calculateBillableWeight(size, weight, deliveryType,transportationMode, config);
        breakdowns.add(new FeeBreakdown(
                "billable_fee",
                Map.of(
                        "weight", weight,
                        "size", size,
                        "delivery_type", deliveryType,
                        "transport_mode", transportationMode
                ),
                billableFee
        ));
        double baseFee = 0;
        if (fromGovernorateId != null && toGovernorateId != null){
            baseFee = calculateBaseFee(fromGovernorateId, toGovernorateId);
            breakdowns.add(new FeeBreakdown(
                    "base_fee",
                    Map.of(
                            "fromGovernorate", fromGovernorateId,
                            "toGovernorate", toGovernorateId
                    ),
                    baseFee
            ));
        }
        double extraDistanceFee = 0;
        if (distance > 0){
            extraDistanceFee = calculateExtraDistanceFee(distance);

        }
        breakdowns.add(new FeeBreakdown(
                "extra_distance_fee",
                Map.of(
                        "distance", distance
                ),
                extraDistanceFee
        ));
        double discount = calculateDiscountIfAny();
        if (discount > 0) {
            breakdowns.add(new FeeBreakdown(
                    "Discount",
                    Map.of("reason", "Promotional/Custom rule"),
                    -discount
            ));
        }
        double total = baseFee + billableFee + extraDistanceFee - discount;

        return new PackageBillDTO(baseFee, billableFee, extraDistanceFee, discount,total, config.getId(), breakdowns);

//        return new PackageBillDTO(baseFee, billableFee, extraDistanceFee, discount, total, config.getId());
    }

    public double calculateBaseFee(Long fromGovernorateId, Long toGovernorateId) {
        if (fromGovernorateId.equals(toGovernorateId)) return 0;

        return governorateFeeRepo.findByFromGovernorateIdAndToGovernorateId(fromGovernorateId, toGovernorateId)
                .orElseThrow(() -> new CustomException(getMessage("our_company_does_not_provide_service_for_this_route")))
                .getFee();
    }

    public double calculateExtraDistanceFee(double distance) {
//        AdditionalDistanceFee additionalDistanceFee = additionalDistanceFeeRepo
//                .findFirstByFromDistanceLessThanEqualAndToDistanceGreaterThanEqual(
//                        distance, distance
//                ).orElse(null);
//
//        return Objects.requireNonNull(additionalDistanceFee).getFee();

        return additionalDistanceFeeRepo
                .findFirstByFromDistanceLessThanEqualAndToDistanceGreaterThanEqual(distance, distance)
                .map(AdditionalDistanceFee::getFee)
                .orElseGet(() ->
                        additionalDistanceFeeRepo.findTopByOrderByToDistanceDesc()
                                .map(AdditionalDistanceFee::getFee)
                                .orElseThrow(() -> new CustomException(getMessage("our_company_does_not_provide_service_for_this_distance")))
                );
    }

    /// ///// TO DO
    public double calculateDiscountIfAny() {
        return 0;
    }

}

