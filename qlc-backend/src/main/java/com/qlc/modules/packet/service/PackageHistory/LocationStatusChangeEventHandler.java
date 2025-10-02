package com.qlc.modules.packet.service.PackageHistory;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;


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
        metadata.put("location_status", pkg.getLocationStatus().name());
        metadata.put("progress", pkg.getLocationStatus().getProgress());

        return factory.createHistory(
                pkg,
                getEventType(),
                getMessage("package_location_changed_description"),
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}
