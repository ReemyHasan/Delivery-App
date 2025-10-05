package com.employee.modules.shared.repository;

import com.employee.modules.shared.model.Onboarding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OnboardingRepository extends JpaRepository<Onboarding, Long> {
    List<Onboarding> findByLocaleOrderByStepAsc(String locale);
}
