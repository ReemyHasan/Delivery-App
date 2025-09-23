package com.qlc.modules.packet.service.PackageHistory;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Component
public class LocationStatusChangeEventHandler implements PackageEventHandler {

    private final PackageHistoryFactory factory;

    public LocationStatusChangeEventHandler(PackageHistoryFactory factory) {
        this.factory = factory;
    }

    @Override
    public PackageEvent getEventType() {
        return PackageEvent.LOCATION_STATUS_CHANGE;
    }

    @Override
    public PackageHistory handle(PackageEntity pkg, Long actorId, String actorType, Map<String, Object> extraData) {
        Map<String, Object> metadata = new HashMap<>();

        if (extraData != null) {
            metadata.putAll(extraData);
        }
        metadata.put("new_location_status", pkg.getLocationStatus().name());

        return factory.createHistory(
                pkg,
                getEventType(),
                "package_location_changed_description",
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}
