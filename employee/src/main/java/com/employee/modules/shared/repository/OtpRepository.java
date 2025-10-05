package com.employee.modules.shared.repository;

import com.employee.general.enums.OTPRelatedType;
import com.employee.general.enums.OtpType;
import com.employee.modules.shared.model.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
    Optional<Otp> findTopByPhoneAndIsUsedFalseOrderByCreatedAtDesc(String phone);

    Optional<Otp> findTopByPhoneAndTypeAndIsUsedFalseOrderByCreatedAtDesc(
            String phone,
            OtpType type
    );

    Optional<Otp> findTopByPhoneAndRelatedTypeAndRelatedIdAndIsUsedFalseOrderByCreatedAtDesc(
            String phone,
            OTPRelatedType relatedType,
            Long relatedId
    );

}
