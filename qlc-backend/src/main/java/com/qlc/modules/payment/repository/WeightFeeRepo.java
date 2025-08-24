package com.qlc.modules.payment.repository;

import com.qlc.modules.payment.model.PricingRule;
import com.qlc.modules.payment.model.WeightFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WeightFeeRepo extends JpaRepository<WeightFee, Long> {

    Optional<WeightFee> findFirstByFromWeightLessThanEqualAndToWeightGreaterThanEqual(
            Double from, Double to);

    Optional<WeightFee> findTopByOrderByToWeightDesc();

}
