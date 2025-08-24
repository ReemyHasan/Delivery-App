package com.qlc.modules.packet.event;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.context.ApplicationEvent;


public class PackageEventRecordedEvent extends ApplicationEvent {

    private final PackageEntity pkg;
    private final PackageEvent eventType;
    private final PackageHistory history;



    public PackageEventRecordedEvent(Object source, PackageEntity pkg, PackageEvent eventType, PackageHistory history) {
        super(source);
        this.pkg = pkg;
        this.eventType = eventType;
        this.history = history;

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

}