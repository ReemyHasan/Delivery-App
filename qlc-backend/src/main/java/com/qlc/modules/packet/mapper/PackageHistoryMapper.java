package com.qlc.modules.packet.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qlc.general.enums.LocationStatus;
import com.qlc.general.exception.CustomException;
import com.qlc.modules.packet.dto.response.PackageHistoryTrackDTO;
import com.qlc.modules.packet.model.PackageHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
@RequiredArgsConstructor
public class PackageHistoryMapper {

    public static PackageHistoryTrackDTO toDto(PackageHistory packageHistory){
        Map<String, Object> data = extractDataFromMetadata(packageHistory.getMetadata());
        return new PackageHistoryTrackDTO(
                LocationStatus.valueOf((String)data.get("new_location_status")),
                toDouble(firstAvailable(data, "currentWarehouseLatitude", "nextWarehouseLatitude")),
                toDouble(firstAvailable(data, "currentWarehouseLongitude", "nextWarehouseLongitude")),
                (String)firstAvailable(data, "currentWarehouseCity", "nextWarehouseCity"),
                (String)firstAvailable(data, "currentWarehouseGovernorate", "nextWarehouseGovernorate"),
                packageHistory.getCreatedAt()
        );
    }

    private static Object firstAvailable(Map<String, Object> data, String... keys) {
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


    private static Map<String, Object> extractDataFromMetadata(String metadataJson) {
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
