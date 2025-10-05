package com.employee.modules.payment.repository;

import com.employee.modules.payment.model.SizeFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SizeFeeRepo extends JpaRepository<SizeFee, Long> {

    Optional<SizeFee> findFirstByFromSizeLessThanEqualAndToSizeGreaterThanEqual(
           Double from, Double to);


    Optional<SizeFee> findTopByOrderByToSizeDesc();

}
