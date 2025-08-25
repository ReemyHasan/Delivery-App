package com.qlc.modules.packet.service;

import com.qlc.general.enums.PackageEvent;
import com.qlc.infrastructure.service.FirebaseNotificationService;
import com.qlc.modules.packet.event.PackageEventRecordedEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import com.qlc.modules.packet.repository.PackageHistoryRepository;
import com.qlc.modules.packet.service.PackageHistory.PackageEventHandler;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PackageHistoryService {

    private final Map<PackageEvent, PackageEventHandler> handlers;
    private final PackageHistoryRepository historyRepository;
    private final ApplicationEventPublisher eventPublisher;

    public PackageHistoryService(List<PackageEventHandler> handlerList,
                                 PackageHistoryRepository historyRepository,
                                 ApplicationEventPublisher eventPublisher) {
        this.historyRepository = historyRepository;
        this.eventPublisher = eventPublisher;
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(PackageEventHandler::getEventType, h -> h));
    }

    public void recordEvent(PackageEntity pkg, PackageEvent eventType,
                            Long actorId, String actorType, Map<String, Object> extraData, boolean publishMessage, String fcmToken) {
        PackageEventHandler handler = handlers.get(eventType);
        if (handler == null) {
            throw new IllegalArgumentException("No handler for event " + eventType);
        }

        PackageHistory history = handler.handle(pkg, actorId, actorType, extraData);
        historyRepository.save(history);


        if (publishMessage){
            eventPublisher.publishEvent(new PackageEventRecordedEvent(this, pkg, eventType, history,fcmToken ));

        }

    }

}