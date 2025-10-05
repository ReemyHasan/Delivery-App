package com.employee.modules.payment.repository;

import com.employee.modules.payment.model.GovernorateFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GovernorateFeeRepo extends JpaRepository<GovernorateFee, Long> {
    Optional<GovernorateFee> findByFromGovernorateIdAndToGovernorateId(Long fromGovernorateId, Long toGovernorateId);

}
