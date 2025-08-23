package com.qlc.modules.packet.service.PackageHistory;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class PackageApprovedEventHandler implements PackageEventHandler {

    private final PackageHistoryFactory factory;

    public PackageApprovedEventHandler(PackageHistoryFactory factory) {
        this.factory = factory;
    }

    @Override
    public PackageEvent getEventType() {
        return PackageEvent.APPROVED;
    }

    @Override
    public PackageHistory handle(PackageEntity pkg, Long actorId, String actorType) {
        Map<String, Object> metadata = Map.of(
                "approval_status", pkg.getDeliveryStatus().name(),
                "approved_by", actorId
        );

        return factory.createHistory(
                pkg,
                PackageEvent.APPROVED,
                getMessage("package_verified_approved."),
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}