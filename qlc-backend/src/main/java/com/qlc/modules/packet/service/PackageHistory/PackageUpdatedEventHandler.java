package com.qlc.modules.packet.service.PackageHistory;


import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class PackageUpdatedEventHandler implements PackageEventHandler {

    private final PackageHistoryFactory factory;

    public PackageUpdatedEventHandler(PackageHistoryFactory factory) {
        this.factory = factory;
    }

    @Override
    public PackageEvent getEventType() {
        return PackageEvent.UPDATE_PACKAGE_BY_EMPLOYEE;
    }

    @Override
    public PackageHistory handle(PackageEntity pkg, Long actorId, String actorType, Map<String, Object> extraData) {
        Map<String, Object> metadata = new HashMap<>();
//        metadata.put("old_data", );

        if (extraData != null) {
            metadata.putAll(extraData);
        }



        return factory.createHistory(
                pkg,
                getEventType(),
                getMessage("update_package_by_employee_description"),
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}