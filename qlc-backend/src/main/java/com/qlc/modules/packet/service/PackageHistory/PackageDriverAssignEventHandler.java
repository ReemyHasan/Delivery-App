package com.qlc.modules.packet.service.PackageHistory;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class PackageDriverAssignEventHandler implements PackageEventHandler {

    private final PackageHistoryFactory factory;

    public PackageDriverAssignEventHandler(PackageHistoryFactory factory) {
        this.factory = factory;
    }

    @Override
    public PackageEvent getEventType() {
        return PackageEvent.DRIVER_ASSIGNMENT;
    }

    @Override
    public PackageHistory handle(PackageEntity pkg, Long actorId, String actorType, Map<String, Object> extraData) {
        Map<String, Object> metadata = new HashMap<>();

        if (extraData != null) {
            metadata.putAll(extraData);
        }
        return factory.createHistory(
                pkg,
                getEventType(),
                "driver_assignment_description",
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}
