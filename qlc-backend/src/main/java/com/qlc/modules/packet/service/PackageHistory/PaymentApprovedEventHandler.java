package com.qlc.modules.packet.service.PackageHistory;

import com.qlc.general.enums.PackageEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class PaymentApprovedEventHandler implements PackageEventHandler {

    private final PackageHistoryFactory factory;

    public PaymentApprovedEventHandler(PackageHistoryFactory factory) {
        this.factory = factory;
    }

    @Override
    public PackageEvent getEventType() {
        return PackageEvent.PAYMENT_APPROVED;
    }

    @Override
    public PackageHistory handle(PackageEntity pkg, Long actorId, String actorType, Map<String, Object> extraData) {

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("payment_approved", pkg.getPaymentStatus());

        if (extraData != null) {
            metadata.putAll(extraData);
        }

        return factory.createHistory(
                pkg,
                getEventType(),
                getMessage("package_payment_approved_description"),
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}