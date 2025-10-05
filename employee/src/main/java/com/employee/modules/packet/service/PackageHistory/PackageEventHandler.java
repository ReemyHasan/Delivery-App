package com.employee.modules.packet.service.PackageHistory;

import com.employee.general.enums.PackageEvent;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.PackageHistory;

import java.util.Map;

public interface PackageEventHandler {
    PackageEvent getEventType();
    PackageHistory handle(PackageEntity pkg, Long actorId, String actorType, Map<String, Object> extraData);
}