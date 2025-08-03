package com.qlc.infrastructure.middleware.client;

import com.qlc.modules.shared.service.AuthUser;

public interface ClientRequestGuard {
    void check(AuthUser user, String path);
}