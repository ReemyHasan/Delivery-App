package com.employee.modules.payment.repository;

import com.employee.modules.payment.model.PricingConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PricingConfigurationRepository extends JpaRepository<PricingConfiguration, Long> {
    Optional<PricingConfiguration> findFirstByIsActiveTrueOrderByIdAsc();
    Optional<PricingConfiguration> findFirstByIsActiveTrue();

}
