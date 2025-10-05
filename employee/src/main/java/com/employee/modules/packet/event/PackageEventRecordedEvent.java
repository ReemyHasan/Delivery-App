package com.employee.modules.packet.event;

import com.employee.general.enums.PackageEvent;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.PackageHistory;
import org.springframework.context.ApplicationEvent;


public class PackageEventRecordedEvent extends ApplicationEvent {

    private final PackageEntity pkg;
    private final PackageEvent eventType;
    private final PackageHistory history;
    private final String fcmToken;



    public PackageEventRecordedEvent(Object source, PackageEntity pkg, PackageEvent eventType, PackageHistory history, String fcmToken) {
        super(source);
        this.pkg = pkg;
        this.eventType = eventType;
        this.history = history;
        this.fcmToken = fcmToken;


    }

    public PackageEntity getPkg() {
        return pkg;
    }

    public PackageEvent getEventType() {
        return eventType;
    }

    public PackageHistory getHistory() {
        return history;
    }
    public String getFcmToken() {
        return fcmToken;
    }
}