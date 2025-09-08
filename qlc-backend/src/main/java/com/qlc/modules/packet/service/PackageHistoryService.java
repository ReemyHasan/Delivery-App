package com.qlc.modules.packet.service;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.packet.dto.response.PackageHistoryTrackDTO;
import com.qlc.modules.packet.event.PackageEventRecordedEvent;
import com.qlc.modules.packet.mapper.PackageHistoryMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import com.qlc.modules.packet.repository.PackageHistoryRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.packet.service.PackageHistory.PackageEventHandler;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class PackageHistoryService {

    private final Map<PackageEvent, PackageEventHandler> handlers;
    private final PackageHistoryRepository historyRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final PackageRepository packageRepository;

    public PackageHistoryService(List<PackageEventHandler> handlerList,
                                 PackageHistoryRepository historyRepository,
                                 ApplicationEventPublisher eventPublisher, PackageRepository packageRepository) {
        this.historyRepository = historyRepository;
        this.eventPublisher = eventPublisher;
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(PackageEventHandler::getEventType, h -> h));
        this.packageRepository = packageRepository;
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

    public List<PackageHistoryTrackDTO> trackPackage(Client client, Long packageId){
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation
        if (!pkg.getSender().getId().equals(client.getId()) &&
                (pkg.getReceiverId() == null ||!pkg.getReceiverId().equals(client.getId()))) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        return historyRepository.findAllByPackageEntityIdAndEventType(packageId, PackageEvent.LOCATION_STATUS_CHANGE).stream()
                .map(PackageHistoryMapper::toDto)
                .collect(Collectors.toList());
    }

}