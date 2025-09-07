package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.LocationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
public class PackageHistoryTrackDTO {
    private LocationStatus locationStatus;
    private double currentLatitude;
    private double currentLongitude;
    private String cityName;
    private String governorateName;
    private LocalDateTime time;
}
