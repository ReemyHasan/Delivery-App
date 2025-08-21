package com.qlc.modules.payment.service;

import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.payment.model.AdditionalDistanceFee;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.model.WeightFee;
import com.qlc.modules.payment.repository.AdditionalDistanceFeeRepo;
import com.qlc.modules.payment.repository.GovernorateFeeRepo;
import com.qlc.modules.payment.repository.PricingConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static com.qlc.general.utils.PublicFunctions.getMessage;
@Service
@RequiredArgsConstructor
public class FeeCalculatorService {

    private final GovernorateFeeRepo governorateFeeRepo;
    private final PricingConfigurationRepository pricingConfigRepo;
    private final PricingStrategyResolver strategyResolver;
    private final AdditionalDistanceFeeRepo additionalDistanceFeeRepo;

    public PackageBillDTO calculateTotalBill(Long fromGovernorateId,
                                     Long toGovernorateId,
                                     double size,
                                     double weight,
                                     double distance,
                                             String transportationMode, // in km
                                     String deliveryType) throws BadRequestException {

        PricingConfiguration config = pricingConfigRepo.findFirstByIsActiveTrueOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException(getMessage("no_active_pricing_configuration_found")));

        String strategyName = config.getStrategy();
        PricingStrategy strategy = strategyResolver.resolve(strategyName);

        double billableFee = strategy.calculateBillableWeight(size, weight, deliveryType,transportationMode, config);
        double baseFee = calculateBaseFee(fromGovernorateId, toGovernorateId);

        double extraDistanceFee = 0;
        if (distance > 0){
            extraDistanceFee = calculateExtraDistanceFee(distance);

        }
        double discount = calculateDiscountIfAny();

        double total = baseFee + billableFee + extraDistanceFee - discount;
        return new PackageBillDTO(baseFee, billableFee, extraDistanceFee, discount, total, config.getId());
    }

    public double calculateBaseFee(Long fromGovernorateId, Long toGovernorateId) {
        if (fromGovernorateId.equals(toGovernorateId)) return 0;

        return governorateFeeRepo.findByFromGovernorateIdAndToGovernorateId(fromGovernorateId, toGovernorateId)
                .orElseThrow(() -> new RuntimeException("No fee configured between governorates"))
                .getFee();
    }

    public double calculateExtraDistanceFee(double distance) {
        AdditionalDistanceFee additionalDistanceFee = additionalDistanceFeeRepo
                .findFirstByFromDistanceLessThanEqualAndToDistanceGreaterThanEqual(
                        distance, distance
                ).orElse(null);

        return Objects.requireNonNull(additionalDistanceFee).getFee();
    }

    /// ///// TO DO
    public double calculateDiscountIfAny() {
        return 0;
    }

}

