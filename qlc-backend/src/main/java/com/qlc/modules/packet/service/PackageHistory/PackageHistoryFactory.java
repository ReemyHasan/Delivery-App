package com.qlc.modules.packet.service.PackageHistory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Null;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PackageHistoryFactory {

    private final ObjectMapper objectMapper;

    public PackageHistory createHistory(PackageEntity pkg, PackageEvent eventType,
                                        String description, Map<String, Object> metadata,
                                        Long actorId, String actorType,
                                        @Nullable Double latitude,@Nullable Double longitude) {
        try {
            return PackageHistory.builder()
                    .packageEntity(pkg)
                    .eventType(eventType)
                    .description(description)
                    .metadata(objectMapper.writeValueAsString(metadata))
                    .actorId(actorId)
                    .actorType(actorType)
                    .latitude(latitude)
                    .longitude(longitude)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize metadata for package history", e);
        }
    }
}