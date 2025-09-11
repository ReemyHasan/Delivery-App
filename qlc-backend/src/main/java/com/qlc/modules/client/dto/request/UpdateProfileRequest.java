package com.qlc.modules.client.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;


@ValidateUpdateProfile
public class UpdateProfileRequest {

    private String full_name;
    private String gender;
    private LocalDate birth_date;

    private String email;
    private Long governorateId;
    private Long cityId;
    private String homeAddress;

    @JsonIgnore
    private Long clientId;

    public UpdateProfileRequest(String full_name, String gender, LocalDate birth_date, String email, Long governorateId, Long cityId, String homeAddress, Long clientId) {
        this.full_name = full_name;
        this.gender = gender;
        this.birth_date = birth_date;
        this.email = email;
        this.governorateId = governorateId;
        this.cityId = cityId;
        this.homeAddress = homeAddress;
        this.clientId = clientId;
    }

    public UpdateProfileRequest() {
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirth_date() {
        return birth_date;
    }

    public void setBirth_date(LocalDate birth_date) {
        this.birth_date = birth_date;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getGovernorateId() {
        return governorateId;
    }

    public void setGovernorateId(Long governorateId) {
        this.governorateId = governorateId;
    }

    public Long getCityId() {
        return cityId;
    }

    public void setCityId(Long cityId) {
        this.cityId = cityId;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }
}
