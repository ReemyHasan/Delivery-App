package com.qlc.modules.client.model;

import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import com.qlc.modules.shared.service.AuthUser;
import com.qlc.general.enums.Gender;
import com.qlc.general.enums.Language;
import com.qlc.general.enums.UserType;
import jakarta.persistence.*;
import lombok.*;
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
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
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

    @CreationTimestamp
    @Column(updatable = false)
    protected LocalDateTime createdAt;

    @UpdateTimestamp
    protected LocalDateTime updatedAt;


    protected LocalDateTime deletedAt;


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
    public String getCurrentStatus() { return this.getStatus().toString(); }

    @Override
    public String getUserDeviceFingerPrint() { return this.getDeviceFingerprint(); }

    @Override
    public LocalDateTime getDeletedStatus() { return this.getDeletedAt(); }

    @Override
    public Boolean getCompleteProfile() { return this.getIsComplete(); }

    @Override
    public Boolean getPhoneVerified() {
        return this.getIsPhoneNumberVerified();
    }

}