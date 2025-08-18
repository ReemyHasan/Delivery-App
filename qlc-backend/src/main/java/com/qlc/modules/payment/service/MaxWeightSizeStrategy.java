package com.qlc.modules.payment.service;

import com.qlc.general.enums.DeliveryType;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.model.SizeFee;
import com.qlc.modules.payment.model.WeightFee;
import com.qlc.modules.payment.repository.SizeFeeRepo;
import com.qlc.modules.payment.repository.WeightFeeRepo;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Component;

@Component("Max Weight Size")
@RequiredArgsConstructor
public class MaxWeightSizeStrategy implements PricingStrategy {

    private final SizeFeeRepo sizeFeeRepository;
    private final WeightFeeRepo weightFeeRepository;

    @Override
    public double calculateBillableWeight(double size, double weight,
                                         String deliveryType,
                                          String transportationMode, PricingConfiguration config) throws BadRequestException {
        SizeFee sizeFee = sizeFeeRepository
                .findFirstByFromSizeLessThanEqualAndToSizeGreaterThanEqual(
                        size, size
                ).orElse(null);

        WeightFee weightFee = weightFeeRepository
                .findFirstByFromWeightLessThanEqualAndToWeightGreaterThanEqual(
                        weight, weight
                ).orElse(null);

        if (sizeFee == null && weightFee == null) {
            throw new BadRequestException("No pricing fee found for given size or weight.");
        }

        if (sizeFee == null) return weightFee.getFee();
        if (weightFee == null) return sizeFee.getFee();

        return Math.max(sizeFee.getFee(), weightFee.getFee());
    }
}
