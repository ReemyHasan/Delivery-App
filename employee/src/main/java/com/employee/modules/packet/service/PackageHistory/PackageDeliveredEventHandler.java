package com.employee.modules.packet.service.PackageHistory;

import com.employee.general.enums.PackageEvent;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.PackageHistory;
import com.employee.modules.packet.service.PackageHistory.PackageEventHandler;
import com.employee.modules.packet.service.PackageHistory.PackageHistoryFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Component
public class PackageDeliveredEventHandler  implements PackageEventHandler {

    private final PackageHistoryFactory factory;

    public PackageDeliveredEventHandler(PackageHistoryFactory factory) {
        this.factory = factory;
    }

    @Override
    public PackageEvent getEventType() {
        return PackageEvent.DELIVERED;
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
                getMessage("package_delivered_description"),
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}
