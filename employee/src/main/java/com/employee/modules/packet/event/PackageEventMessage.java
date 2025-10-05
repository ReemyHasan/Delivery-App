package com.employee.modules.packet.event;

import com.employee.general.enums.PackageEvent;

import java.util.Arrays;
import java.util.Optional;

import static com.employee.general.utils.PublicFunctions.getMessage;

public enum PackageEventMessage {

    REJECTED(PackageEvent.REJECTED, "your_package_has_rejected"),
    APPROVED(PackageEvent.APPROVED, "your_package_has_approved"),
    DELIVERED(PackageEvent.DELIVERED, "package_delivered"),
    CANCELLED(PackageEvent.CANCELLED, "package_cancelled"),
    RETURNED(PackageEvent.RETURNED, "package_returned"),
    LOST(PackageEvent.LOST, "package_lost"),
    GROUP_ASSIGNMENT_CHANGE(PackageEvent.GROUP_ASSIGNMENT_CHANGE, "group_assignment_change"),
    DRIVER_ASSIGNMENT(PackageEvent.DRIVER_ASSIGNMENT, "driver_assignment"),
    UPDATE_PACKAGE_BY_EMPLOYEE(PackageEvent.UPDATE_PACKAGE_BY_EMPLOYEE, "update_package_by_employee"),
    LOCATION_STATUS_CHANGE(PackageEvent.LOCATION_STATUS_CHANGE, "package_location_change");

    private final PackageEvent event;
    private final String messageKey;

    PackageEventMessage(PackageEvent event, String messageKey) {
        this.event = event;
        this.messageKey = messageKey;
    }

    public PackageEvent getEvent() {
        return event;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public String resolveMessage() {
        return getMessage(messageKey);
    }

    public static Optional<PackageEventMessage> fromEvent(PackageEvent event) {
        return Arrays.stream(values())
                .filter(e -> e.getEvent() == event)
                .findFirst();
    }
}