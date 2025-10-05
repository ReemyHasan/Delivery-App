package com.employee.infrastructure.middleware.employee;

import com.employee.modules.shared.service.AuthUser;

public interface EmployeeRequestGuard  {
    void check(AuthUser user, String path);
}