package com.employee.modules.client.dto.response;

import com.employee.general.enums.Gender;
import com.employee.general.enums.Language;
import com.employee.modules.client.model.ClientStatus;
import com.employee.modules.client.model.ProfileReviewStatus;
import com.employee.modules.shared.dto.response.CityDTO;
import com.employee.modules.shared.dto.response.GovernorateDTO;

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

    public String getFullName() {
        return fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public ClientStatus getStatus() {
        return status;
    }

    public Gender getGender() {
        return gender;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public Language getPreferredLanguage() {
        return preferredLanguage;
    }

    public GovernorateDTO getGovernorate() {
        return governorate;
    }

    public CityDTO getCity() {
        return city;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public Boolean getIsComplete() {
        return isComplete;
    }

    public ProfileReviewStatus getProfileReviewStatus() {
        return profileReviewStatus;
    }

    public String getFcmToken() {
        return fcmToken;
    }

}
