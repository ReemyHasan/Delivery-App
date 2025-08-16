package com.qlc.infrastructure.middleware.employee;

import com.qlc.modules.shared.service.AuthUser;

public interface EmployeeRequestGuard  {
    void check(AuthUser user, String path);
}