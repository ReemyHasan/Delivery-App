package com.qlc.modules.shared.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.shared.dto.response.OnboardingDTO;
import com.qlc.modules.shared.dto.response.StaticPageDTO;
import com.qlc.modules.shared.service.ResourcesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ResourcesController {

    private final ResourcesService resourcesService;

    public ResourcesController(ResourcesService resourcesService) {
        this.resourcesService = resourcesService;
    }

    @GetMapping(RouteConstants.StaticData.GOVERNORATES)
    public ResponseEntity<ApiResponse<List<GovernorateDTO>>> getAllGovernorates() {
        return ResponseEntity.ok(new ApiResponse<>(true, "", resourcesService.getAllGovernorates()));
    }

//    @GetMapping(RouteConstants.StaticData.CITIES)
//    public ResponseEntity<ApiResponse<List<CityDTO>>> getAllCities() {
//        return ResponseEntity.ok(new ApiResponse<>(true, "", resourcesService.getAllCities()));
//    }

    @GetMapping(RouteConstants.StaticData.GOVERNORATE_CITIES)
    public ResponseEntity<ApiResponse<List<CityDTO>>> getCitiesByGovernorate(@PathVariable Long governorateId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "", resourcesService.getCitiesByGovernorateId(governorateId)));
    }

    @GetMapping(RouteConstants.StaticData.ONBOARDING)
    public ResponseEntity<ApiResponse<List<OnboardingDTO>>> getAllOnboardings() {
        return ResponseEntity.ok(new ApiResponse<>(true, "", resourcesService.getTranslatedOnboardings()));
    }

    @GetMapping(RouteConstants.StaticData.PRIVACY_POLICY)
    public ResponseEntity<ApiResponse<StaticPageDTO>> getPrivacyPolicy(
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale
    ) {
        return ResponseEntity.ok(new ApiResponse<>(true, "", resourcesService.getPrivacyPolicy(locale)));
    }

    @GetMapping(RouteConstants.StaticData.TERMS_CONDITIONS)
    public ResponseEntity<ApiResponse<StaticPageDTO>> getTermsAndConditions(
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "", resourcesService.getTermsAndConditions(locale))
        );
    }
}