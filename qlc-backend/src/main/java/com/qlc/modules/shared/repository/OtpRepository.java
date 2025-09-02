package com.qlc.modules.shared.repository;

import com.qlc.general.enums.OTPRelatedType;
import com.qlc.general.enums.OtpType;
import com.qlc.modules.shared.model.Otp;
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
