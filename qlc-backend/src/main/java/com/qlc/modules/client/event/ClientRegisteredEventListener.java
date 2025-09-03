package com.qlc.modules.client.event;


import com.qlc.modules.shared.service.NotificationPreferenceService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ClientRegisteredEventListener {

    private final NotificationPreferenceService notificationTypeService;

    public ClientRegisteredEventListener(NotificationPreferenceService notificationTypeService){
        this.notificationTypeService = notificationTypeService;
    }

    @Async
    @EventListener
    public void handleEvent(ClientRegisteredEvent event) {
        notificationTypeService.initializePreferences(event.getClient());
    }
}
