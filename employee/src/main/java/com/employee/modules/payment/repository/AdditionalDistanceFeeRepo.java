package com.employee.modules.payment.repository;


import com.employee.modules.payment.model.AdditionalDistanceFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdditionalDistanceFeeRepo extends JpaRepository<AdditionalDistanceFee, Long> {

    Optional<AdditionalDistanceFee> findFirstByFromDistanceLessThanEqualAndToDistanceGreaterThanEqual(
            Double from, Double to);

    // Get the fee with the maximum 'toDistance'
    Optional<AdditionalDistanceFee> findTopByOrderByToDistanceDesc();
}
