package com.qlc.modules.packet.dto.request.PackageValidationRules;

import com.qlc.general.enums.DeliveryType;
import com.qlc.modules.packet.dto.request.BasePackageRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;
public class CoordinatesRequiredForDeliveryTypeValidator
        implements ConstraintValidator<CoordinatesRequired, BasePackageRequest> {

    @Override
    public boolean isValid(BasePackageRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getDeliveryType() == null) {
            return true;
        }

        DeliveryType type;
        try {
            type = DeliveryType.valueOf(request.getDeliveryType());
        } catch (Exception e) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (type == DeliveryType.RECEIVER_TO_DOOR || type == DeliveryType.DOOR_TO_DOOR) {
            if (request.getLastDestinationLatitude() == null || request.getLastDestinationLongitude() == null) {
                context.buildConstraintViolationWithTemplate("Destination coordinates are required")
                        .addPropertyNode("lastDestinationLatitude")
                        .addConstraintViolation();
                valid = false;
            }
        }

        if (type == DeliveryType.SENDER_TO_DOOR || type == DeliveryType.DOOR_TO_DOOR) {
            if (request.getPickupLatitude() == null || request.getPickupLongitude() == null) {
                context.buildConstraintViolationWithTemplate("Pickup coordinates are required")
                        .addPropertyNode("pickupLatitude")
                        .addConstraintViolation();
                valid = false;
            }
        }

        return valid;
    }
}
