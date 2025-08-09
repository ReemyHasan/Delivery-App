package com.qlc.modules.payment.service;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.TransportMode;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.model.WeightFee;
import com.qlc.modules.payment.repository.WeightFeeRepo;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component("Dimensional Weight")
public class DimensionalWeightStrategy implements PricingStrategy {
    private final WeightFeeRepo weightFeeRepository;

    @Override
    public double calculateBillableWeight(double size, double weight,
                                         String deliveryType,
                                          String transportationMode, PricingConfiguration config)  throws BadRequestException {
        double dimensionalFactor = deliveryType.equalsIgnoreCase(TransportMode.LAND.name())
                ? Float.parseFloat(config.getDimensional_factor_land())
                : Float.parseFloat(config.getDimensional_factor_air());

        double dimensionalWeight = size / dimensionalFactor;


        double highest = Math.max(dimensionalWeight, weight);

        WeightFee weightFee = weightFeeRepository
                .findFirstByFromWeightLessThanEqualAndToWeightGreaterThanEqual(
                        highest, highest
                ).orElse(null);

        if (weightFee == null) {
            throw new BadRequestException("No pricing fee found for given size or weight.");
        }

        return weightFee.getFee();
    }
}
