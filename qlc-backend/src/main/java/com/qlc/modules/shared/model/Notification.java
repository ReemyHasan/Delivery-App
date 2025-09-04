package com.qlc.modules.shared.model;


import com.qlc.general.enums.ActorType;
import com.qlc.general.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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

}
