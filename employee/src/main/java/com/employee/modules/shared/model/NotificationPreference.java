package com.employee.modules.shared.model;

import com.employee.general.enums.NotificationType;
import com.employee.general.enums.UserType;
import jakarta.persistence.*;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private Long actorId;

    @Enumerated(EnumType.STRING)
    private UserType actorType;

    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;

    private boolean isEnabled = true;

    public NotificationPreference() {
    }

    public NotificationPreference(Long id, Long actorId, UserType actorType, NotificationType notificationType, boolean isEnabled) {
        this.id = id;
        this.actorId = actorId;
        this.actorType = actorType;
        this.notificationType = notificationType;
        this.isEnabled = isEnabled;
    }

    public NotificationPreference(Builder builder) {
        this.actorId = builder.actorId;
        this.actorType = builder.actorType;
        this.notificationType = builder.notificationType;
        this.isEnabled = builder.isEnabled;
    }

    public Long getId() {
        return id;
    }

    public Long getActorId() {
        return actorId;
    }

    public void setActorId(Long actorId) {
        this.actorId = actorId;
    }

    public UserType getActorType() {
        return actorType;
    }

    public void setActorType(UserType actorType) {
        this.actorType = actorType;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }
    public static class Builder{
        private Long actorId;
        private UserType actorType;
        private NotificationType notificationType;
        private boolean isEnabled = true;

        public Builder actorId(Long actorId){
            this.actorId = actorId;
            return this;
        }
        public Builder actorType(UserType actorType){
            this.actorType = actorType;
            return this;
        }
        public Builder notificationType(NotificationType notificationType){
            this.notificationType = notificationType;
            return this;
        }
        public Builder isEnabled(boolean isEnabled){
            this.isEnabled = isEnabled;
            return this;
        }

        public NotificationPreference build(){
            return new NotificationPreference(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}
