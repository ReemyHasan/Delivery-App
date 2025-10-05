package com.employee.modules.employee.model;


import com.employee.general.enums.Gender;
import com.employee.general.enums.Language;
import com.employee.general.enums.UserType;
import com.employee.modules.shared.model.City;
import com.employee.modules.shared.model.Governorate;
import com.employee.modules.shared.service.AuthUser;
import com.employee.modules.warehouse.model.Warehouse;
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
@Table(name = "employees")
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE employees SET deleted_at = NOW() WHERE id = ?")
public class Employee implements AuthUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Enumerated(EnumType.STRING)
    private EmployeeStatus status;


    private String fullName;
    private String nationalId;
    private String phoneNumber;
    private String password;

    @Enumerated(EnumType.STRING)
    private Gender gender;
    private String email;
    private LocalDate birthDate;


    @Column(name = "temp_device_fingerprint")
    private String tempDeviceFingerprint;

    @Column(name = "device_fingerprint")
    private String deviceFingerprint;

    @Column(name = "profile_image")
    private String profileImage;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    @ManyToOne
    @JoinColumn(name = "governorate_id")
    private Governorate governorate;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;


    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(columnDefinition = "TEXT")
    private String homeAddress;


    @Column(name = "front_view_national_id_image")
    private String frontViewNationalIdImage;

    @Column(name = "back_view_national_id_image")
    private String backViewNationalIdImage;


    @Enumerated(EnumType.STRING)
    private Language preferredLanguage;


    @Column(columnDefinition = "TEXT")
    private String fcmToken;


    private LocalDateTime deletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
    private Boolean isPhoneNumberVerified = false;


    protected Employee(){}

    private Employee(Builder builder){
        this.status = builder.status;
        this.fullName = builder.fullName;
        this.nationalId = builder.nationalId;
        this.phoneNumber = builder.phoneNumber;
        this.password = builder.password;
        this.gender = builder.gender;
        this.email = builder.email;
        this.birthDate = builder.birthDate;
        this.tempDeviceFingerprint = builder.tempDeviceFingerprint;
        this.deviceFingerprint = builder.deviceFingerprint;
        this.profileImage = builder.profileImage;
        this.role = builder.role;
        this.governorate = builder.governorate;
        this.city = builder.city;
        this.warehouse = builder.warehouse;
        this.homeAddress = builder.homeAddress;
        this.frontViewNationalIdImage = builder.frontViewNationalIdImage;
        this.backViewNationalIdImage = builder.backViewNationalIdImage;
        this.preferredLanguage = builder.preferredLanguage;
        this.fcmToken = builder.fcmToken;
        this.isPhoneNumberVerified = builder.isPhoneNumberVerified;
    }

    @Override
    public Long getId() {
        return id;
    }

    public EmployeeStatus getStatus() {
        return status;
    }

    public void setStatus(EmployeeStatus status) {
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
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

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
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

    public Language getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(Language preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getPhoneNumberVerified() {
        return isPhoneNumberVerified;
    }

    public void setPhoneNumberVerified(Boolean phoneNumberVerified) {
        isPhoneNumberVerified = phoneNumberVerified;
    }

    @Override
    public String getUsername() {
        return this.getPhoneNumber();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"));
    }

    @Override
    public UserType getType() {
        return UserType.EMPLOYEE;
    }



    @Override
    public Language getPreferLanguage() { return this.getPreferredLanguage(); }

    @Override
    public String getCurrentStatus() {
        return this.getStatus().toString();
    }

    @Override
    public String getUserDeviceFingerPrint() {
        return this.getDeviceFingerprint();
    }

    @Override
    public LocalDateTime getDeletedStatus() {
        return this.getDeletedAt();
    }


    @Override
    public String getProfileReviewCurrentStatus() {
        return "REVIEWED_AND_ACTIVATED";
    }

    @Override
    public Boolean getCompleteProfile() {
        return true;
    }
    @Override
    public Boolean getPhoneVerified() {
        return this.getPhoneNumberVerified();
    }

    public static class Builder {
        private EmployeeStatus status;
        private String fullName;
        private String nationalId;
        private String phoneNumber;
        private String password;
        private Gender gender;
        private String email;
        private LocalDate birthDate;
        private String tempDeviceFingerprint;
        private String deviceFingerprint;
        private String profileImage;
        private Role role;
        private Governorate governorate;
        private City city;
        private Warehouse warehouse;
        private String homeAddress;
        private String frontViewNationalIdImage;
        private String backViewNationalIdImage;
        private Language preferredLanguage;
        private String fcmToken;
        private Boolean isPhoneNumberVerified = false;

        public Builder status(EmployeeStatus status){
            this.status = status;
            return this;
        }
        public Builder fullName(String fullName){
            this.fullName = fullName;
            return this;
        }
        public Builder nationalId(String nationalId){
            this.nationalId = nationalId;
            return this;
        }
        public Builder phoneNumber(String phoneNumber){
            this.phoneNumber = phoneNumber;
            return this;
        }
        public Builder password(String password){
            this.password = password;
            return this;
        }
        public Builder gender(Gender gender){
            this.gender = gender;
            return this;
        }
        public Builder email(String email){
            this.email = email;
            return this;
        }
        public Builder birthDate(LocalDate birthDate){
            this.birthDate = birthDate;
            return this;
        }
        public Builder tempDeviceFingerprint(String tempDeviceFingerprint){
            this.tempDeviceFingerprint = tempDeviceFingerprint;
            return this;
        }
        public Builder deviceFingerprint(String deviceFingerprint){
            this.deviceFingerprint = deviceFingerprint;
            return this;
        }
        public Builder profileImage(String profileImage){
            this.profileImage = profileImage;
            return this;
        }
        public Builder role(Role role){
            this.role = role;
            return this;
        }
        public Builder governorate(Governorate governorate){
            this.governorate = governorate;
            return this;
        }
        public Builder city(City city){
            this.city = city;
            return this;
        }
        public Builder warehouse(Warehouse warehouse){
            this.warehouse = warehouse;
            return this;
        }
        public Builder homeAddress(String homeAddress){
            this.homeAddress = homeAddress;
            return this;
        }
        public Builder frontViewNationalIdImage(String frontViewNationalIdImage){
            this.frontViewNationalIdImage = frontViewNationalIdImage;
            return this;
        }
        public Builder backViewNationalIdImage(String backViewNationalIdImage){
            this.backViewNationalIdImage = backViewNationalIdImage;
            return this;
        }
        public Builder preferredLanguage(Language preferredLanguage){
            this.preferredLanguage = preferredLanguage;
            return this;
        }
        public Builder fcmToken(String fcmToken){
            this.fcmToken = fcmToken;
            return this;
        }
        public Builder isPhoneNumberVerified(Boolean isPhoneNumberVerified){
            this.isPhoneNumberVerified = isPhoneNumberVerified;
            return this;
        }

        public Employee build(){
            return new Employee(this);
        }
    }
    public static Builder builder() {
        return new Builder();
    }
}
