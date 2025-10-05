package com.employee.modules.client.model;

import com.employee.general.enums.Gender;
import com.employee.general.enums.Language;
import com.employee.general.enums.UserType;
import com.employee.modules.client.model.ProfileReviewStatus;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.shared.model.City;
import com.employee.modules.shared.model.Governorate;
import com.employee.modules.shared.service.AuthUser;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "clients")
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE packages SET deleted_at = NOW() WHERE id = ?")
public class Client implements AuthUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private ClientStatus status = ClientStatus.PENDING;

    private String fullName;
    private String nationalId;
    private String phoneNumber;
    private String password;

    @Enumerated(EnumType.STRING)
    private Gender gender;
    private String email;
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    private Language preferredLanguage;


    @Column(name = "temp_device_fingerprint")
    private String tempDeviceFingerprint;

    @Column(name = "device_fingerprint")
    private String deviceFingerprint;

    @Column(name = "profile_image")
    private String profileImage;

    @ManyToOne
    @JoinColumn(name = "governorate_id")
    private Governorate governorate;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;

    @Column(columnDefinition = "TEXT")
    private String homeAddress;

    @Column(name = "front_view_national_id_image")
    private String frontViewNationalIdImage;

    @Column(name = "back_view_national_id_image")
    private String backViewNationalIdImage;


    private Boolean isComplete = false;
    private Boolean isPhoneNumberVerified = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "profile_review_status")
    private ProfileReviewStatus profileReviewStatus = ProfileReviewStatus.PENDING;


    @Column(columnDefinition = "TEXT")
    private String fcmToken;


    @ManyToOne
    @JoinColumn(name = "verified_by")
    private Employee verifiedBy;

    private String rejectionReason;

    @CreationTimestamp
    @Column(updatable = false)
    protected LocalDateTime createdAt;

    @UpdateTimestamp
    protected LocalDateTime updatedAt;


    protected LocalDateTime deletedAt;

    protected Client(){

    }
    private Client(Builder builder){
        this.status = builder.status;
        this.fullName = builder.fullName;
        this.nationalId = builder.nationalId;
        this.phoneNumber = builder.phoneNumber;
        this.password = builder.password;
        this.gender = builder.gender;
        this.email = builder.email;
        this.birthDate = builder.birthDate;
        this.preferredLanguage = builder.preferredLanguage;
        this.tempDeviceFingerprint = builder.tempDeviceFingerprint;
        this.deviceFingerprint = builder.deviceFingerprint;
        this.profileImage = builder.profileImage;
        this.governorate = builder.governorate;
        this.city = builder.city;
        this.homeAddress = builder.homeAddress;
        this.frontViewNationalIdImage = builder.frontViewNationalIdImage;
        this.backViewNationalIdImage = builder.backViewNationalIdImage;
        this.isComplete = builder.isComplete;
        this.isPhoneNumberVerified = builder.isPhoneNumberVerified;
        this.profileReviewStatus = builder.profileReviewStatus;
        this.fcmToken = builder.fcmToken;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.deletedAt = builder.deletedAt;
    }

    @Override
    public Long getId() {
        return id;
    }

    public ClientStatus getStatus() {
        return status;
    }

    public void setStatus(ClientStatus status) {
        this.status = status;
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

    @Override
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getTempDeviceFingerprint() {
        return tempDeviceFingerprint;
    }

    public void setTempDeviceFingerprint(String tempDeviceFingerprint) {
        this.tempDeviceFingerprint = tempDeviceFingerprint;
    }

    public String getDeviceFingerprint() {
        return deviceFingerprint;
    }

    public void setDeviceFingerprint(String deviceFingerprint) {
        this.deviceFingerprint = deviceFingerprint;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public Governorate getGovernorate() {
        return governorate;
    }

    public void setGovernorate(Governorate governorate) {
        this.governorate = governorate;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public String getFrontViewNationalIdImage() {
        return frontViewNationalIdImage;
    }

    public void setFrontViewNationalIdImage(String frontViewNationalIdImage) {
        this.frontViewNationalIdImage = frontViewNationalIdImage;
    }

    public String getBackViewNationalIdImage() {
        return backViewNationalIdImage;
    }

    public void setBackViewNationalIdImage(String backViewNationalIdImage) {
        this.backViewNationalIdImage = backViewNationalIdImage;
    }

    public Boolean getComplete() {
        return isComplete;
    }

    public void setComplete(Boolean complete) {
        isComplete = complete;
    }

    public Boolean getPhoneNumberVerified() {
        return isPhoneNumberVerified;
    }

    public void setPhoneNumberVerified(Boolean phoneNumberVerified) {
        isPhoneNumberVerified = phoneNumberVerified;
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

    public Employee getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(Employee verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public static class Builder {
        private ClientStatus status;
        private String fullName;
        private String nationalId;
        private String phoneNumber;
        private String password;
        private Gender gender;
        private String email;
        private LocalDate birthDate;
        private Language preferredLanguage;
        private String tempDeviceFingerprint;
        private String deviceFingerprint;
        private String profileImage;
        private Governorate governorate;
        private City city;
        private String homeAddress;
        private String frontViewNationalIdImage;
        private String backViewNationalIdImage;
        private Boolean isComplete;
        private Boolean isPhoneNumberVerified;
        private ProfileReviewStatus profileReviewStatus;
        private String fcmToken;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;

        public Builder status(ClientStatus status) {
            this.status = status;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder nationalId(String nationalId) {
            this.nationalId = nationalId;
            return this;
        }

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder gender(Gender gender) {
            this.gender = gender;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder birthDate(LocalDate birthDate) {
            this.birthDate = birthDate;
            return this;
        }

        public Builder preferredLanguage(Language preferredLanguage) {
            this.preferredLanguage = preferredLanguage;
            return this;
        }

        public Builder tempDeviceFingerprint(String tempDeviceFingerprint) {
            this.tempDeviceFingerprint = tempDeviceFingerprint;
            return this;
        }

        public Builder deviceFingerprint(String deviceFingerprint) {
            this.deviceFingerprint = deviceFingerprint;
            return this;
        }

        public Builder profileImage(String profileImage) {
            this.profileImage = profileImage;
            return this;
        }

        public Builder governorate(Governorate governorate) {
            this.governorate = governorate;
            return this;
        }

        public Builder city(City city) {
            this.city = city;
            return this;
        }

        public Builder homeAddress(String homeAddress) {
            this.homeAddress = homeAddress;
            return this;
        }

        public Builder frontViewNationalIdImage(String frontViewNationalIdImage) {
            this.frontViewNationalIdImage = frontViewNationalIdImage;
            return this;
        }

        public Builder backViewNationalIdImage(String backViewNationalIdImage) {
            this.backViewNationalIdImage = backViewNationalIdImage;
            return this;
        }

        public Builder isComplete(Boolean complete) {
            isComplete = complete;
            return this;
        }

        public Builder isPhoneNumberVerified(Boolean phoneNumberVerified) {
            isPhoneNumberVerified = phoneNumberVerified;
            return this;
        }

        public Builder profileReviewStatus(ProfileReviewStatus profileReviewStatus) {
            this.profileReviewStatus = profileReviewStatus;
            return this;
        }

        public Builder fcmToken(String fcmToken) {
            this.fcmToken = fcmToken;
            return this;
        }

        public Client build() {
            return new Client(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean hasCompletedProfile() {
        return fullName != null &&
                phoneNumber != null &&
                nationalId != null &&
                gender != null &&
                birthDate != null &&
                governorate != null &&
                city != null &&
                frontViewNationalIdImage != null &&
                backViewNationalIdImage != null;
    }

    @Override
    public String getUsername() { return this.getPhoneNumber(); }
//
//    @Override
//    public String getPassword() { return this.getPassword(); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_CLIENT"));
    }

//    @Override
//    public Long getId() { return this.getId(); }

    @Override
    public UserType getType() { return UserType.CLIENT; }


    @Override
    public Language getPreferLanguage() { return this.getPreferredLanguage(); }

    @Override
    public String getProfileReviewCurrentStatus() {
        return this.getProfileReviewStatus().name();
    }

    @Override
    public String getCurrentStatus() { return this.getStatus().toString(); }

    @Override
    public String getUserDeviceFingerPrint() { return this.getDeviceFingerprint(); }

    @Override
    public LocalDateTime getDeletedStatus() { return this.getDeletedAt(); }

    @Override
    public Boolean getCompleteProfile() { return this.getComplete(); }

    @Override
    public Boolean getPhoneVerified() {
        return this.getPhoneNumberVerified();
    }

}