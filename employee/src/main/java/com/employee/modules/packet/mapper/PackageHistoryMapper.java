package com.employee.modules.packet.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.employee.general.enums.LocationStatus;
import com.employee.general.exception.CustomException;
import com.employee.modules.packet.dto.response.PackageHistoryTrackDTO;
import com.employee.modules.packet.model.PackageHistory;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Component
public class PackageHistoryMapper {

    public static PackageHistoryTrackDTO toDto(PackageHistory packageHistory){
        Map<String, Object> data = extractDataFromMetadata(packageHistory.getMetadata());
        return new PackageHistoryTrackDTO(
                LocationStatus.valueOf((String)data.get("location_status")),
                (int)data.get("progress"),
                packageHistory.getCreatedAt()
        );
    }

    public static Object firstAvailable(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            if (data.containsKey(key) && data.get(key) != null) {
                return data.get(key);
            }
        }
        return null; // or throw exception if mandatory
    }

    private static double toDouble(Object value) {
        if (value == null) return 0.0; // or throw exception
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(value.toString());
    }


    public static Map<String, Object> extractDataFromMetadata(String metadataJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();

            return objectMapper.readValue(
                    metadataJson,
                    new TypeReference<Map<String, Object>>() {}
            );
        } catch (JsonProcessingException e) {
            throw new CustomException(getMessage("invalid_metadata_format"));
        }
    }
}
