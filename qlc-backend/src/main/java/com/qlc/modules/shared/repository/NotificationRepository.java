package com.qlc.modules.shared.repository;

import com.qlc.general.enums.ActorType;
import com.qlc.modules.shared.model.Notification;
import io.lettuce.core.dynamic.annotation.Param;
import io.micrometer.observation.ObservationFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {


    Page<Notification> findByActorIdAndActorTypeOrderByCreatedAtDesc(Long actorId, ActorType actorType, Pageable pageable);

    List<Notification>  findByActorIdAndActorTypeAndIsReadFalse(Long actorId, ActorType actorType);


    @Transactional
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.actorId = :actorId AND n.actorType = :actorType AND n.isRead = false")
    void markNotificationsRead(@Param("actorId") Long actorId, @Param("actorType") ActorType actorType);

    void deleteByActorIdAndActorType(Long actorId, ActorType actorType);


    @Query(value = """
        SELECT id, title, message, notification_type, is_read, created_at, actor_id, actor_type, group_label
        FROM (
            SELECT n.*,
                   CASE
                       WHEN DATE(n.created_at) = CURDATE() THEN 'today'
                       WHEN DATE(n.created_at) = CURDATE() - INTERVAL 1 DAY THEN 'yesterday'
                       ELSE 'earlier'
                   END AS group_label,
                   ROW_NUMBER() OVER (
                       PARTITION BY 
                           CASE
                               WHEN DATE(n.created_at) = CURDATE() THEN 'today'
                               WHEN DATE(n.created_at) = CURDATE() - INTERVAL 1 DAY THEN 'yesterday'
                               ELSE 'earlier'
                           END
                       ORDER BY n.created_at DESC
                   ) as rn
            FROM notifications n
            WHERE n.actor_id = :actorId
              AND n.actor_type = :actorType
        ) sub
        WHERE rn <= 3
        ORDER BY 
            CASE group_label
                WHEN 'today' THEN 1
                WHEN 'yesterday' THEN 2
                ELSE 3
            END,
            created_at DESC
        """, nativeQuery = true)
    List<Map<String, Object>> findTop3Grouped(@Param("actorId") Long actorId, @Param("actorType") String actorType);

}