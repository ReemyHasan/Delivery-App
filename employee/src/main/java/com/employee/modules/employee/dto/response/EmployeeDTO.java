package com.employee.modules.employee.dto.response;

import com.employee.general.enums.Gender;
import com.employee.general.enums.Language;
import com.employee.modules.employee.dto.response.PermissionResponse;
import com.employee.modules.employee.dto.response.RoleDTO;
import com.employee.modules.employee.model.EmployeeStatus;
import com.employee.modules.shared.dto.response.CityDTO;
import com.employee.modules.shared.dto.response.GovernorateDTO;
import com.employee.modules.warehouse.dto.response.WarehouseEmployeeDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class EmployeeDTO {

    private Long id;
    private String fullName;
    private String nationalId;
    private String phoneNumber;
    private EmployeeStatus status;
    private Gender gender;
    private String email;
    private LocalDate birthDate;
    private Language preferredLanguage;
    private GovernorateDTO governorate;
    private CityDTO city;
    private String homeAddress;
    private LocalDateTime createdAt;


    private String profileImage;
    private WarehouseEmployeeDTO warehouse;

    private RoleDTO role;

    private List<PermissionResponse> permissions;
    private String fcmToken;

    public EmployeeDTO(Long id, String fullName, String nationalId, String phoneNumber, EmployeeStatus status, Gender gender, String email, LocalDate birthDate, Language preferredLanguage, GovernorateDTO governorate, CityDTO city, String homeAddress, LocalDateTime createdAt, String profileImage, WarehouseEmployeeDTO warehouse, RoleDTO role, List<PermissionResponse> permissions, String fcmToken) {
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
        this.warehouse = warehouse;
        this.role = role;
        this.permissions = permissions;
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

    public EmployeeStatus getStatus() {
        return status;
    }

    public void setStatus(EmployeeStatus status) {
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

    public WarehouseEmployeeDTO getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(WarehouseEmployeeDTO warehouse) {
        this.warehouse = warehouse;
    }

    public RoleDTO getRole() {
        return role;
    }

    public void setRole(RoleDTO role) {
        this.role = role;
    }

    public List<PermissionResponse> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<PermissionResponse> permissions) {
        this.permissions = permissions;
    }
}
