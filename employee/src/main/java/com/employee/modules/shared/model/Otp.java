package com.employee.modules.shared.model;


import com.employee.general.enums.NotificationChannel;
import com.employee.general.enums.OTPRelatedType;
import com.employee.general.enums.OtpType;
import com.employee.general.enums.UserType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "otp")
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

    public Otp() {
    }

    public Otp(Long id, Long userId, UserType userType, String phone, String code, NotificationChannel channel, OtpType type, LocalDateTime expiresAt, int attempts, boolean isUsed, Long relatedId, OTPRelatedType relatedType, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.userType = userType;
        this.phone = phone;
        this.code = code;
        this.channel = channel;
        this.type = type;
        this.expiresAt = expiresAt;
        this.attempts = attempts;
        this.isUsed = isUsed;
        this.relatedId = relatedId;
        this.relatedType = relatedType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Otp(Builder builder) {
        this.userId = builder.userId;
        this.userType = builder.userType;
        this.phone = builder.phone;
        this.code = builder.code;
        this.channel = builder.channel;
        this.type = builder.type;
        this.expiresAt = builder.expiresAt;
        this.attempts = builder.attempts;
        this.isUsed = builder.isUsed;
        this.relatedId = builder.relatedId;
        this.relatedType = builder.relatedType;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public OtpType getType() {
        return type;
    }

    public void setType(OtpType type) {
        this.type = type;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }

    public Long getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Long relatedId) {
        this.relatedId = relatedId;
    }

    public OTPRelatedType getRelatedType() {
        return relatedType;
    }

    public void setRelatedType(OTPRelatedType relatedType) {
        this.relatedType = relatedType;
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

    public static class Builder{
        private Long userId;
        private UserType userType;
        private String phone;
        private String code;
        private NotificationChannel channel;
        private OtpType type;
        private LocalDateTime expiresAt;
        private int attempts = 0;
        private boolean isUsed = false;
        private Long relatedId;
        private OTPRelatedType relatedType;

        public Builder userId(Long userId){
            this.userId = userId;
            return this;
        }
        public Builder userType(UserType userType){
            this.userType = userType;
            return this;
        }
        public Builder phone(String phone){
            this.phone = phone;
            return this;
        }
        public Builder code(String code){
            this.code = code;
            return this;
        }
        public Builder channel(NotificationChannel channel){
            this.channel = channel;
            return this;
        }
        public Builder type(OtpType type){
            this.type = type;
            return this;
        }
        public Builder expiresAt(LocalDateTime expiresAt){
            this.expiresAt = expiresAt;
            return this;
        }
        public Builder attempts(int attempts){
            this.attempts = attempts;
            return this;
        }
        public Builder isUsed(boolean isUsed){
            this.isUsed = isUsed;
            return this;
        }
        public Builder relatedId(Long relatedId){
            this.relatedId = relatedId;
            return this;
        }
        public Builder relatedType(OTPRelatedType relatedType){
            this.relatedType = relatedType;
            return this;
        }

        public Otp build(){
            return new Otp(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}
