package com.qlc.modules.client.dto.response;

import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import com.qlc.modules.client.model.ClientStatus;
import com.qlc.general.enums.Gender;
import com.qlc.general.enums.Language;
import com.qlc.modules.client.model.ProfileReviewStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ClientDTO {

    private Long id;
    private String fullName;
    private String nationalId;
    private String phoneNumber;
    private ClientStatus status;
    private Gender gender;
    private String email;
    private LocalDate birthDate;
    private Language preferredLanguage;
    private GovernorateDTO governorate;
    private CityDTO city;
    private String homeAddress;
    private LocalDateTime createdAt;


    private String profileImage;

//    private String frontViewNationalIdImage;
//    private String backViewNationalIdImage;


    private Boolean isComplete;
    private ProfileReviewStatus profileReviewStatus;

    private String fcmToken;

    public ClientDTO(Long id, String fullName, String nationalId, String phoneNumber, ClientStatus status, Gender gender, String email, LocalDate birthDate, Language preferredLanguage, GovernorateDTO governorate, CityDTO city, String homeAddress, LocalDateTime createdAt, String profileImage, Boolean isComplete, ProfileReviewStatus profileReviewStatus, String fcmToken) {
        this.id = id;
        this.fullName = fullName;
        this.nationalId = nationalId;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.gender = gender;
        this.email = email;
        this.birthDate = birthDate;
        this.preferredLanguage = preferredLanguage;
        this.governorate = governorate;
        this.city = city;
        this.homeAddress = homeAddress;
        this.createdAt = createdAt;
        this.profileImage = profileImage;
        this.isComplete = isComplete;
        this.profileReviewStatus = profileReviewStatus;
        this.fcmToken = fcmToken;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public ClientStatus getStatus() {
        return status;
    }

    public void setStatus(ClientStatus status) {
        this.status = status;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public Language getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(Language preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public GovernorateDTO getGovernorate() {
        return governorate;
    }

    public void setGovernorate(GovernorateDTO governorate) {
        this.governorate = governorate;
    }

    public CityDTO getCity() {
        return city;
    }

    public void setCity(CityDTO city) {
        this.city = city;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public Boolean getIsComplete() {
        return isComplete;
    }

    public void setIsComplete(Boolean complete) {
        isComplete = complete;
    }

    public ProfileReviewStatus getProfileReviewStatus() {
        return profileReviewStatus;
    }

    public void setProfileReviewStatus(ProfileReviewStatus profileReviewStatus) {
        this.profileReviewStatus = profileReviewStatus;
    }

    public String getFcmToken() {
        return fcmToken;
    }


    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

}
