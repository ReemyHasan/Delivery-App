package com.qlc.modules.employee.model;


import com.qlc.general.enums.Gender;
import com.qlc.general.enums.Language;
import com.qlc.general.enums.UserType;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import com.qlc.modules.shared.service.AuthUser;
import com.qlc.modules.warehouse.model.Warehouse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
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
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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
    public Boolean getCompleteProfile() {
        return true;
    }
    @Override
    public Boolean getPhoneVerified() {
        return this.getIsPhoneNumberVerified();
    }
}
