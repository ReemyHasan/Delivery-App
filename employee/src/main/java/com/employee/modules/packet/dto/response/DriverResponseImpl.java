package com.employee.modules.packet.dto.response;

import com.employee.modules.packet.dto.response.DriverResponse;

public record DriverResponseImpl(
Long id
) implements DriverResponse
{
    @Override
    public Long getId() {
        return id;
    }
}

