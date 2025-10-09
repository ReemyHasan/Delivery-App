package com.employee.modules.packet.dto.response;

import com.employee.modules.packet.dto.response.DriverResponse;

public record DriverResponseImpl(
Long id,
String fullName
) implements DriverResponse
{
    @Override
    public Long getId() {
        return id;
    }

    @Override
    public String getFullName() {
        return fullName;
    }
}

