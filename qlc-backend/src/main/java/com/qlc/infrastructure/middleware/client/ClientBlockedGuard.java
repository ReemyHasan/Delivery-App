package com.qlc.infrastructure.middleware.client;

import com.qlc.general.enums.BlockedScope;
import com.qlc.modules.client.model.ClientStatus;
import com.qlc.general.exception.UserBlockedException;
import com.qlc.modules.shared.service.AuthUser;
import com.qlc.modules.shared.service.security.BlockService;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Component
public class ClientBlockedGuard implements ClientRequestGuard {

    private final BlockService blockService;

    public ClientBlockedGuard(BlockService blockService) {
        this.blockService = blockService;
    }

    @Override
    public void check(AuthUser user, String path) {

        boolean blocked = blockService
                .isBlocked(BlockedScope.DEVICE_FINGERPRINT, user.getUserDeviceFingerPrint());

        if (blocked) {
            throw new UserBlockedException(getMessage("user.banned"));

        }

        if (Objects.equals(user.getCurrentStatus(), ClientStatus.BLOCKED.name())) {
            throw new UserBlockedException(getMessage("user.banned"));
        }
    }
}