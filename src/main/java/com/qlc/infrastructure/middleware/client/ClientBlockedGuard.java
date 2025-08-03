package com.qlc.infrastructure.middleware.client;

import com.qlc.modules.shared.enums.BlockedScope;
import com.qlc.modules.shared.enums.ClientStatus;
import com.qlc.modules.shared.exception.UserBlockedException;
import com.qlc.modules.shared.model.BlockedSource;
import com.qlc.modules.shared.repository.BlockedSourceRepository;
import com.qlc.modules.shared.service.AuthUser;
import com.qlc.modules.shared.service.security.BlockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.chrono.ChronoLocalDateTime;
import java.util.Objects;
import java.util.Optional;

import static com.qlc.modules.shared.utils.PublicFunctions.getMessage;


@Component
@RequiredArgsConstructor
public class ClientBlockedGuard implements ClientRequestGuard {

    private final BlockService blockService;

    @Override
    public void check(AuthUser user, String path) {

        Boolean blocked = blockService
                .isBlocked(BlockedScope.DEVICE_FINGERPRINT, user.getUserDeviceFingerPrint());

        if (blocked) {
            throw new UserBlockedException(getMessage("user.banned"));

        }

        if (Objects.equals(user.getCurrentStatus(), ClientStatus.BLOCKED.name())) {
            throw new UserBlockedException(getMessage("user.banned"));
        }
    }
}