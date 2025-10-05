package com.employee.modules.packet.service;

import com.employee.general.enums.PackageEvent;
import com.employee.general.exception.CustomException;
import com.employee.modules.packet.dto.response.PackageHistoryTrackDTO;
import com.employee.modules.packet.event.PackageEventRecordedEvent;
import com.employee.modules.packet.mapper.PackageHistoryMapper;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.PackageHistory;
import com.employee.modules.packet.repository.PackageHistoryRepository;
import com.employee.modules.packet.repository.PackageRepository;
import com.employee.modules.packet.service.PackageHistory.PackageEventHandler;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Component
public class PackageHistoryService {

    private final Map<PackageEvent, PackageEventHandler> handlers;
    private final PackageHistoryRepository historyRepository;
    private final ApplicationEventPublisher eventPublisher;

    public PackageHistoryService(List<PackageEventHandler> handlerList,
                                 PackageHistoryRepository historyRepository,
                                 ApplicationEventPublisher eventPublisher, PackageRepository packageRepository) {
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

    public List<PackageHistoryTrackDTO> findAllByPackageEntityIdAndEventType(Long packageId,PackageEvent event){
        return historyRepository.findAllByPackageEntityIdAndEventType(packageId, event).stream()
                .filter(ph -> {
                    Map<String, Object> data = PackageHistoryMapper.extractDataFromMetadata(ph.getMetadata());
                    String status = (String) data.get("new_location_status");
                    return status == null || !status.contains("MAIN_HUB");
                })
                .map(PackageHistoryMapper::toDto)
                .collect(Collectors.toList());
    }

    public PackageHistory findTopByPackageEntityIdOrderByCreatedAtDesc(Long packageId){
        return historyRepository.findTopByPackageEntityIdOrderByCreatedAtDesc(packageId)
                .orElseThrow(() -> new CustomException(getMessage("no_previous_event")));
    }
}