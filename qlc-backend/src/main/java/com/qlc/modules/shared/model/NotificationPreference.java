package com.qlc.modules.shared.model;

import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.UserType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notification_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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

}
