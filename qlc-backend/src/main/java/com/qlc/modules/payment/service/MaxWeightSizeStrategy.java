package com.qlc.modules.payment.service;

import com.qlc.general.exception.CustomException;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.model.SizeFee;
import com.qlc.modules.payment.model.WeightFee;
import com.qlc.modules.payment.repository.SizeFeeRepo;
import com.qlc.modules.payment.repository.WeightFeeRepo;
import org.springframework.stereotype.Component;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component("Max Weight Size")
public class MaxWeightSizeStrategy implements PricingStrategy {

    private final SizeFeeRepo sizeFeeRepository;
    private final WeightFeeRepo weightFeeRepository;

    public MaxWeightSizeStrategy(SizeFeeRepo sizeFeeRepository, WeightFeeRepo weightFeeRepository) {
        this.sizeFeeRepository = sizeFeeRepository;
        this.weightFeeRepository = weightFeeRepository;
    }

    @Override
    public double calculateBillableWeight(double size, double weight,
                                         String deliveryType,
                                          String transportationMode, PricingConfiguration config) {
//        SizeFee sizeFee = sizeFeeRepository
//                .findFirstByFromSizeLessThanEqualAndToSizeGreaterThanEqual(
//                        size, size
//                ).orElse(null);

        Double sizeFee = sizeFeeRepository
                .findFirstByFromSizeLessThanEqualAndToSizeGreaterThanEqual(
                        size, size
                ).map(SizeFee::getFee)
                .orElseGet(() ->
                        sizeFeeRepository.findTopByOrderByToSizeDesc()
                                .map(SizeFee::getFee)
                                .orElse(null)
                );

        Double weightFee = weightFeeRepository
                .findFirstByFromWeightLessThanEqualAndToWeightGreaterThanEqual(weight, weight)
                .map(WeightFee::getFee)
                .orElseGet(() ->
                        weightFeeRepository.findTopByOrderByToWeightDesc()
                                .map(WeightFee::getFee)
                                .orElse(null)
                );

//        WeightFee weightFee = weightFeeRepository
//                .findFirstByFromWeightLessThanEqualAndToWeightGreaterThanEqual(
//                        weight, weight
//                ).orElse(null);

        if (sizeFee == null && weightFee == null) {
            throw new CustomException(getMessage("no_pricing_fee_configured"));
        }

        if (sizeFee == null) return weightFee;
        if (weightFee == null) return sizeFee;

        return Math.max(sizeFee, weightFee);
    }
}
