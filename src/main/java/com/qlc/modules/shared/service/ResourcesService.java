package com.qlc.modules.shared.service;


import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.repository.CityRepository;
import com.qlc.modules.shared.repository.GovernorateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

import static com.qlc.modules.shared.utils.PublicFunctions.getMessage;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourcesService {
    private final GovernorateRepository governorateRepository;
    private final CityRepository cityRepository;
    private final RedisCacheService redisCacheService;


    private static final String CITY_LIST_KEY = "cities:all";
    private static final String GOVERNORATE_LIST_KEY = "governorates:all";


    public List<GovernorateDTO> getAllGovernorates() {
        List<GovernorateDTO> cached = redisCacheService.get(GOVERNORATE_LIST_KEY, new TypeReference<>() {
        });
        if (cached != null) return cached;

        List<GovernorateDTO> result = governorateRepository.findAll().stream()
                .map(governorate -> new GovernorateDTO(governorate.getId(), governorate.getNameEn(), governorate.getNameAr()))
                .toList();

        redisCacheService.put(GOVERNORATE_LIST_KEY, result, Duration.ofMinutes(10));
        return result;
    }


    public List<CityDTO> getAllCities() {
        List<CityDTO> cached = redisCacheService.get(CITY_LIST_KEY, new TypeReference<>() {
        });
        if (cached != null) return cached;

        List<CityDTO> result = cityRepository.findAll().stream()
                .map(city -> new CityDTO(city.getId(), city.getNameEn(), city.getNameAr()))
                .toList();

        redisCacheService.put(CITY_LIST_KEY, result, Duration.ofMinutes(10));
        return result;
    }

    public List<CityDTO> getCitiesByGovernorateId(Long governorateId) {
        String cacheKey = "cities:governorate:" + governorateId;

        List<CityDTO> cached = redisCacheService.get(cacheKey, new TypeReference<>() {});
        if (cached != null) return cached;

        List<CityDTO> result = cityRepository.findByGovernorateId(governorateId).stream()
                .map(city -> new CityDTO(city.getId(), city.getNameEn(), city.getNameAr()))
                .toList();

        redisCacheService.put(cacheKey, result, Duration.ofMinutes(10));
        return result;
    }

    public City validateCityBelongsToGovernorate(Long cityId, Long governorateId) throws BadRequestException {
        return cityRepository.findByIdAndGovernorateId(cityId, governorateId)
                .orElseThrow(() -> new BadRequestException(getMessage("city_not_exist_or_not_belong_to_governorate")));
    }

}
