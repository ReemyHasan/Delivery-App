package com.qlc.modules.shared.service;


import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import com.qlc.modules.shared.dto.response.OnboardingDTO;
import com.qlc.modules.shared.dto.response.StaticPageDTO;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.StaticPage;
import com.qlc.modules.shared.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class ResourcesService {
    private final GovernorateRepository governorateRepository;
    private final CityRepository cityRepository;
    private final OnboardingRepository onboardingRepository;
    private final StaticPageRepository staticPageRepository;
    private final StaticPageTranslationRepository translationRepository;
    private final RedisCacheService redisCacheService;


    private static final String CITY_LIST_KEY = "cities:all";
    private static final String GOVERNORATE_LIST_KEY = "governorates:all";
    private static final String ONBOARDING_LIST_KEY_PREFIX = "onboardings:locale:";
    private static final int SAVED_DATA_IN_MINUTES = 60;

    public ResourcesService(GovernorateRepository governorateRepository, CityRepository cityRepository, OnboardingRepository onboardingRepository, StaticPageRepository staticPageRepository, StaticPageTranslationRepository translationRepository, RedisCacheService redisCacheService) {
        this.governorateRepository = governorateRepository;
        this.cityRepository = cityRepository;
        this.onboardingRepository = onboardingRepository;
        this.staticPageRepository = staticPageRepository;
        this.translationRepository = translationRepository;
        this.redisCacheService = redisCacheService;
    }


    public List<GovernorateDTO> getAllGovernorates() {
        List<GovernorateDTO> cached = redisCacheService.get(GOVERNORATE_LIST_KEY, new TypeReference<>() {
        });
        if (cached != null) return cached;

        List<GovernorateDTO> result = governorateRepository.findAll().stream()
                .map(governorate -> new GovernorateDTO(governorate.getId(), governorate.getNameEn(), governorate.getNameAr()))
                .toList();

        redisCacheService.put(GOVERNORATE_LIST_KEY, result, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return result;
    }


    public List<CityDTO> getAllCities() {
        List<CityDTO> cached = redisCacheService.get(CITY_LIST_KEY, new TypeReference<>() {
        });
        if (cached != null) return cached;

        List<CityDTO> result = cityRepository.findAll().stream()
                .map(city -> new CityDTO(city.getId(), city.getNameEn(), city.getNameAr()))
                .toList();

        redisCacheService.put(CITY_LIST_KEY, result, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return result;
    }

    public List<CityDTO> getCitiesByGovernorateId(Long governorateId) {
        String cacheKey = "cities:governorate:" + governorateId;

        List<CityDTO> cached = redisCacheService.get(cacheKey, new TypeReference<>() {});
        if (cached != null) return cached;

        List<CityDTO> result = cityRepository.findByGovernorateId(governorateId).stream()
                .map(city -> new CityDTO(city.getId(), city.getNameEn(), city.getNameAr()))
                .toList();

        redisCacheService.put(cacheKey, result, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return result;
    }

    public GovernorateDTO validateGovernorate(Long governorateId) {
        List<GovernorateDTO> governorates = getAllGovernorates();

        return governorates.stream()
                .filter(gov -> gov.getId().equals(governorateId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(getMessage("governorate_not_exist")));
    }

    public City validateCityBelongsToGovernorate(Long cityId, Long governorateId) {
        return cityRepository.findByIdAndGovernorateId(cityId, governorateId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("city_not_exist_or_not_belong_to_governorate")));
    }


    public List<OnboardingDTO> getTranslatedOnboardings() {
        Locale locale = LocaleContextHolder.getLocale();
        String lang = locale.getLanguage();

        String cacheKey = ONBOARDING_LIST_KEY_PREFIX + lang;

        List<OnboardingDTO> cached = redisCacheService.get(cacheKey, new TypeReference<>() {});
        if (cached != null) return cached;

        List<OnboardingDTO> result = onboardingRepository.findByLocaleOrderByStepAsc(lang).stream()
                .map(o -> new OnboardingDTO(
                        o.getId(),
                        o.getTitle(),
                        o.getDescription(),
                        o.getStep(),
                        o.getLocale()
                ))
                .toList();

        redisCacheService.put(cacheKey, result, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));

        return result;
    }

    public StaticPageDTO getPrivacyPolicy(String locale) {
        return getPage("privacy", locale);
    }

    public StaticPageDTO getTermsAndConditions(String locale) {
        return getPage("terms", locale);
    }


    public StaticPageDTO getPage(String key, String locale) {
        return translationRepository.findByStaticPage_KeyAndLocale(key, locale.toLowerCase())
                .map(t -> new StaticPageDTO(
                        t.getTitle() != null ? t.getTitle() : t.getStaticPage().getTitle(),
                        t.getSubtitle() != null ? t.getSubtitle() : t.getStaticPage().getSubtitle(),
                        t.getContent() != null ? t.getContent() : t.getStaticPage().getContent()
                ))
                .orElseGet(() -> staticPageRepository.findByKey(key)
                        .map(p -> new StaticPageDTO(
                                p.getTitle(),
                                p.getSubtitle(),
                                p.getContent()
                        ))
                        .orElseThrow(() -> new RuntimeException("Page not found: " + key))
                );
    }
}
