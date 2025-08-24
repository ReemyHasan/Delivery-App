package com.qlc.modules.packet.service.PackageHistory;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;

import java.util.Map;

public interface PackageEventHandler {
    PackageEvent getEventType();
    PackageHistory handle(PackageEntity pkg, Long actorId, String actorType, Map<String, Object> extraData);
}