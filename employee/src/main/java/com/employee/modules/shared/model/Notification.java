package com.employee.modules.shared.model;


import com.employee.general.enums.ActorType;
import com.employee.general.enums.NotificationType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String title;
    private String message;
    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;  // general.enums.NotificationType
    private boolean isRead = false;

    private Long actorId;
    @Enumerated(EnumType.STRING)
    private ActorType actorType; // CLIENT, EMPLOYEE

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Notification() {
    }

    public Notification(Long id, String title, String message, NotificationType notificationType, boolean isRead, Long actorId, ActorType actorType, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType;
        this.isRead = isRead;
        this.actorId = actorId;
        this.actorType = actorType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Notification(Builder builder) {
        this.title = builder.title;
        this.message = builder.message;
        this.notificationType = builder.notificationType;
        this.isRead = builder.isRead;
        this.actorId = builder.actorId;
        this.actorType = builder.actorType;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public Long getActorId() {
        return actorId;
    }

    public void setActorId(Long actorId) {
        this.actorId = actorId;
    }

    public ActorType getActorType() {
        return actorType;
    }

    public void setActorType(ActorType actorType) {
        this.actorType = actorType;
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
        private String title;
        private String message;
        private NotificationType notificationType;
        private boolean isRead = false;
        private Long actorId;
        private ActorType actorType;

        public Builder title(String title){
            this.title = title;
            return this;
        }
        public Builder message(String message){
            this.message = message;
            return this;
        }
        public Builder notificationType(NotificationType notificationType){
            this.notificationType = notificationType;
            return this;
        }
        public Builder isRead(boolean isRead){
            this.isRead = isRead;
            return this;
        }
        public Builder actorId(Long actorId){
            this.actorId = actorId;
            return this;
        }
        public Builder actorType(ActorType actorType){
            this.actorType = actorType;
            return this;
        }


        public Notification build(){
            return new Notification(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}
