package com.employee.modules.shared.mapper;

import com.employee.modules.shared.dto.response.OnboardingDTO;
import com.employee.modules.shared.model.Onboarding;
import org.springframework.stereotype.Component;

@Component
public class OnboardingMapper {

    public static OnboardingDTO toDto(Onboarding onboarding) {
        return new OnboardingDTO(onboarding.getId(), onboarding.getTitle(), onboarding.getDescription(),onboarding.getStep(), onboarding.getLocale() );
    }

}