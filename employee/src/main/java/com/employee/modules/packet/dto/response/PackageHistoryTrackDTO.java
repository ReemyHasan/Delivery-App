package com.employee.modules.packet.dto.response;

import com.employee.general.enums.LocationStatus;

import java.time.LocalDateTime;

public class PackageHistoryTrackDTO {
    private LocationStatus locationStatus;
    private int progress;
    private LocalDateTime time;

    public PackageHistoryTrackDTO() {
    }

    public PackageHistoryTrackDTO(LocationStatus locationStatus, int progress, LocalDateTime time) {
        this.locationStatus = locationStatus;
        this.progress = progress;
        this.time = time;
    }

    public LocationStatus getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(LocationStatus locationStatus) {
        this.locationStatus = locationStatus;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }
}
