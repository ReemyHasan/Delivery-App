package com.qlc.modules.payment.service;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.TransportMode;
import com.qlc.general.exception.CustomException;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.model.WeightFee;
import com.qlc.modules.payment.repository.WeightFeeRepo;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Component;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component("Dimensional Weight")
public class DimensionalWeightStrategy implements PricingStrategy {
    private final WeightFeeRepo weightFeeRepository;

    public DimensionalWeightStrategy(WeightFeeRepo weightFeeRepository) {
        this.weightFeeRepository = weightFeeRepository;
    }

    @Override
    public double calculateBillableWeight(double size, double weight,
                                         String deliveryType,
                                          String transportationMode, PricingConfiguration config)  throws BadRequestException {
        double dimensionalFactor = deliveryType.equalsIgnoreCase(TransportMode.LAND.name())
                ? Float.parseFloat(config.getDimensional_factor_land())
                : Float.parseFloat(config.getDimensional_factor_air());

        double dimensionalWeight = size / dimensionalFactor;


        double highest = Math.max(dimensionalWeight, weight);

        return weightFeeRepository
                .findFirstByFromWeightLessThanEqualAndToWeightGreaterThanEqual(highest, highest)
                .map(WeightFee::getFee)
                .orElseGet(() ->
                        weightFeeRepository.findTopByOrderByToWeightDesc()
                                .map(WeightFee::getFee)
                                .orElseThrow(() -> new CustomException(getMessage("no_pricing_fee_configured")))
                );

//        WeightFee weightFee = weightFeeRepository
//                .findFirstByFromWeightLessThanEqualAndToWeightGreaterThanEqual(
//                        highest, highest
//                ).orElse(null);
//
//        if (weightFee == null) {
//            throw new CustomException("No pricing fee found for given size or weight.");
//        }
//
//        return weightFee.getFee();
    }
}
