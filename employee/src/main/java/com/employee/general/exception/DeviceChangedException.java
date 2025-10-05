package com.employee.general.exception;

public class DeviceChangedException extends RuntimeException {
    private final boolean deviceChanged;
    private final String message;

    public DeviceChangedException(String message) {
        super(message);
        this.message = message;
        this.deviceChanged = true; // always true for this case
    }

    public boolean isDeviceChanged() {
        return deviceChanged;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
