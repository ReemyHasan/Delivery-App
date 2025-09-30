package com.qlc.modules.packet.dto.response;

public record DriverResponseImpl(
Long id
) implements DriverResponse
{
    @Override
    public Long getId() {
        return id;
    }
}

