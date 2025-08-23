package com.qlc.modules.shared.model;


import com.qlc.general.enums.NotificationChannel;
import com.qlc.general.enums.OTPRelatedType;
import com.qlc.general.enums.OtpType;
import com.qlc.general.enums.UserType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "otp")
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class Otp {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Enumerated(EnumType.STRING)
    private UserType userType;

    private String phone;
    private String code;

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    private OtpType type;

    private LocalDateTime expiresAt;
    private int attempts = 0;
    private boolean isUsed = false;
    private Long relatedId;


    @Enumerated(EnumType.STRING)
    private OTPRelatedType relatedType;
    @CreationTimestamp
    @Column(updatable = false)
    protected LocalDateTime createdAt;

    @UpdateTimestamp
    protected LocalDateTime updatedAt;


}
