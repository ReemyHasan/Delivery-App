package com.qlc.modules.shared.service;

import com.qlc.general.enums.NotificationType;
import com.qlc.modules.shared.dto.response.GroupedNotificationsDto;
import com.qlc.modules.shared.dto.response.NotificationDto;
import com.qlc.modules.shared.mapper.NotificationMapper;
import com.qlc.modules.shared.model.Notification;
import com.qlc.modules.shared.repository.NotificationRepository;
import com.qlc.modules.shared.repository.NotificationSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationDto createNotification(Long actorId, String actorType, String title, String message, NotificationType notificationType) {
        Notification notification = Notification.builder().notificationType(notificationType.name())
                .actorId(actorId)
                .actorType(actorType)
                .title(title)
                .message(message)
                .build();
        notificationRepository.save(notification);

        return NotificationMapper.toDto(notification);
    }


    public GroupedNotificationsDto getGroupedNotifications(Long actorId, String actorType) {
        List<Map<String, Object>> rows = notificationRepository.findTop3Grouped(actorId, actorType);

        List<NotificationDto> today = new ArrayList<>();
        List<NotificationDto> yesterday = new ArrayList<>();
        List<NotificationDto> earlier = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            Timestamp ts = (Timestamp) row.get("created_at");
            LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;


            NotificationDto dto = new NotificationDto(
                    ((Number) row.get("id")).longValue(),
                    (String) row.get("title"),
                    (String) row.get("message"),
                    (String) row.get("notification_type"),
//                    (Boolean) row.get("is_read"),
                    createdAt
            );

            switch ((String) row.get("group_label")) {
                case "today" -> today.add(dto);
                case "yesterday" -> yesterday.add(dto);
                default -> earlier.add(dto);
            }
        }

        return new GroupedNotificationsDto(today, yesterday, earlier);
    }


    public Page<NotificationDto> getNotificationsByGroup(Long actorId, String actorType, String group, Pageable pageable) {
        Specification<Notification> spec = NotificationSpecifications.belongsToActor(actorId, actorType);

        switch (group.toLowerCase()) {
            case "today" -> spec = spec.and(NotificationSpecifications.isToday());
            case "yesterday" -> spec = spec.and(NotificationSpecifications.isYesterday());
            case "earlier" -> spec = spec.and(NotificationSpecifications.isEarlier());
            default -> throw new IllegalArgumentException("Invalid group: " + group);
        }

        Page<Notification> page = notificationRepository.findAll(spec, pageable);

        //        page.stream()
        //                .filter(n -> !n.isRead())
        //                .forEach(n -> n.setRead(true));


        return page.map(n -> new NotificationDto(
                n.getId(),
                n.getTitle(),
                n.getMessage(),
                n.getNotificationType(),
//                n.isRead(),
                n.getCreatedAt()
        ));
    }
}