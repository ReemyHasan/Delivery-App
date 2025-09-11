package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.LocationStatus;

import java.time.LocalDateTime;

public class PackageHistoryTrackDTO {
    private LocationStatus locationStatus;
    private double currentLatitude;
    private double currentLongitude;
    private String cityName;
    private String governorateName;
    private LocalDateTime time;

    public PackageHistoryTrackDTO() {
    }

    public PackageHistoryTrackDTO(LocationStatus locationStatus, double currentLatitude, double currentLongitude, String cityName, String governorateName, LocalDateTime time) {
        this.locationStatus = locationStatus;
        this.currentLatitude = currentLatitude;
        this.currentLongitude = currentLongitude;
        this.cityName = cityName;
        this.governorateName = governorateName;
        this.time = time;
    }

    public LocationStatus getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(LocationStatus locationStatus) {
        this.locationStatus = locationStatus;
    }

    public double getCurrentLatitude() {
        return currentLatitude;
    }

    public void setCurrentLatitude(double currentLatitude) {
        this.currentLatitude = currentLatitude;
    }

    public double getCurrentLongitude() {
        return currentLongitude;
    }

    public void setCurrentLongitude(double currentLongitude) {
        this.currentLongitude = currentLongitude;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getGovernorateName() {
        return governorateName;
    }

    public void setGovernorateName(String governorateName) {
        this.governorateName = governorateName;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }
}
