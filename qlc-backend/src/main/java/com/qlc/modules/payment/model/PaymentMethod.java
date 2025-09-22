package com.qlc.modules.payment.model;

import com.qlc.general.enums.PaymentType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "payment_methods")
public class PaymentMethod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nameAr;
    private String nameEn;

    private boolean isActive = false;

    private String logoPath;

    @Enumerated(EnumType.STRING)
    private PaymentType type;

    @CreationTimestamp
    @Column(updatable = false)
    protected LocalDateTime createdAt;

    @UpdateTimestamp
    protected LocalDateTime updatedAt;

    public PaymentMethod() {
    }

    public PaymentMethod(Long id, String nameAr, String nameEn, boolean isActive, String logoPath, PaymentType type, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.nameAr = nameAr;
        this.nameEn = nameEn;
        this.isActive = isActive;
        this.logoPath = logoPath;
        this.type = type;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getNameAr() {
        return nameAr;
    }

    public void setNameAr(String nameAr) {
        this.nameAr = nameAr;
    }

    public Long getId() {
        return id;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getLogoPath() {
        return logoPath;
    }

    public void setLogoPath(String logoPath) {
        this.logoPath = logoPath;
    }
    
    public PaymentType getType() {
        return type;
    }

    public void setType(PaymentType type) {
        this.type = type;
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

    public PaymentMethod(Builder builder) {
        this.nameAr = builder.nameAr;
        this.nameEn = builder.nameEn;
        this.isActive = builder.isActive;
        this.logoPath = builder.logoPath;
        this.type = builder.type;
    }

    public static class Builder{
        private String nameAr;
        private String nameEn;
        private boolean isActive = false;
        private String logoPath;
        private PaymentType type;

        public Builder nameAr(String nameAr){
            this.nameAr = nameAr;
            return this;
        }
        public Builder nameEn(String nameEn){
            this.nameEn = nameEn;
            return this;
        }
        public Builder isActive(boolean isActive){
            this.isActive = isActive;
            return this;
        }
        public Builder logoPath(String logoPath){
            this.logoPath = logoPath;
            return this;
        }
        public Builder type(PaymentType type){
            this.type = type;
            return this;
        }

        public PaymentMethod build(){
            return new PaymentMethod(this);
        }
    }

    public static Builder builder(){
        return new Builder();
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PaymentMethod that = (PaymentMethod) obj;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
