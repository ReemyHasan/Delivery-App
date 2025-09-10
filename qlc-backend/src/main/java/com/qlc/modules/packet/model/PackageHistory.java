package com.qlc.modules.packet.model;


import com.qlc.general.enums.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "package_histories")
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE package_histories SET deleted_at = NOW() WHERE id = ?")
public class PackageHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Enumerated(EnumType.STRING)
    private PackageEvent eventType;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private PackageEntity packageEntity;


    @Column(columnDefinition = "TEXT", nullable = true)
    private String description;

    @Column(columnDefinition = "JSON", nullable = true)
    private String metadata;



    @Column(nullable = true)
    private Double latitude;

    @Column(nullable = true)
    private Double longitude;

    @Column(nullable = true)
    private Long actorId;

    private String actorType;// system, client, employee, admin


    private LocalDateTime deletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public PackageHistory() {
    }

    public PackageHistory(Long id, PackageEvent eventType, PackageEntity packageEntity, String description, String metadata, Double latitude, Double longitude, Long actorId, String actorType, LocalDateTime deletedAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.eventType = eventType;
        this.packageEntity = packageEntity;
        this.description = description;
        this.metadata = metadata;
        this.latitude = latitude;
        this.longitude = longitude;
        this.actorId = actorId;
        this.actorType = actorType;
        this.deletedAt = deletedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public PackageHistory(Builder builder) {
        this.eventType = builder.eventType;
        this.packageEntity = builder.packageEntity;
        this.description = builder.description;
        this.metadata = builder.metadata;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.actorId = builder.actorId;
        this.actorType = builder.actorType;
    }

    public Long getId() {
        return id;
    }

    public PackageEvent getEventType() {
        return eventType;
    }

    public void setEventType(PackageEvent eventType) {
        this.eventType = eventType;
    }

    public PackageEntity getPackageEntity() {
        return packageEntity;
    }

    public void setPackageEntity(PackageEntity packageEntity) {
        this.packageEntity = packageEntity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Long getActorId() {
        return actorId;
    }

    public void setActorId(Long actorId) {
        this.actorId = actorId;
    }

    public String getActorType() {
        return actorType;
    }

    public void setActorType(String actorType) {
        this.actorType = actorType;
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

    public static class Builder {
        private PackageEvent eventType;
        private PackageEntity packageEntity;
        private String description;
        private String metadata;
        private Double latitude;
        private Double longitude;
        private Long actorId;
        private String actorType;



        public Builder eventType(PackageEvent eventType){
            this.eventType = eventType;
            return this;
        }
        public Builder packageEntity(PackageEntity packageEntity){
            this.packageEntity = packageEntity;
            return this;
        }
        public Builder description(String description){
            this.description = description;
            return this;
        }
        public Builder metadata(String metadata){
            this.metadata = metadata;
            return this;
        }
        public Builder latitude(Double latitude){
            this.latitude = latitude;
            return this;
        }
        public Builder longitude(Double longitude){
            this.longitude = longitude;
            return this;
        }
        public Builder actorId(Long actorId){
            this.actorId = actorId;
            return this;
        }
        public Builder actorType(String actorType){
            this.actorType = actorType;
            return this;
        }

        public PackageHistory build(){
            return new PackageHistory(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}
