package com.qlc.modules.shared.mapper;

import com.qlc.modules.shared.dto.response.OnboardingDTO;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Onboarding;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OnboardingMapper {

    public static OnboardingDTO toDto(Onboarding onboarding) {
        return new OnboardingDTO(onboarding.getId(), onboarding.getTitle(), onboarding.getDescription(),onboarding.getStep(), onboarding.getLocale() );
    }

}