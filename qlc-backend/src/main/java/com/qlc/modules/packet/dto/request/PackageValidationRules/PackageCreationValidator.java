package com.qlc.modules.packet.dto.request.PackageValidationRules;

import com.qlc.general.enums.DeliveryType;
import com.qlc.modules.packet.dto.request.BasePackageRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.qlc.general.utils.PublicFunctions.getMessage;

public class PackageCreationValidator implements ConstraintValidator<ValidPackageDetails, BasePackageRequest> {

    @Override
    public boolean isValid(BasePackageRequest request, ConstraintValidatorContext context) {
        if (request == null) return true;

        String deliveryType = request.getDeliveryType();
        boolean valid = true;

        context.disableDefaultConstraintViolation();

        if (DeliveryType.DOOR_TO_DOOR.name().equals(deliveryType)) {
            return true;
        }

        if (DeliveryType.SENDER_TO_DOOR.name().equals(deliveryType)) {
            if (request.getDestinationWarehouseId() == null) {
                context.buildConstraintViolationWithTemplate("{destination_packet_shop_must_provided}")
                        .addPropertyNode("destinationWarehouseId")
                        .addConstraintViolation();
                valid = false;
            }
            return valid;
        }

        if (DeliveryType.RECEIVER_TO_DOOR.name().equals(deliveryType)) {
            if (request.getOriginWarehouseId() == null) {
                context.buildConstraintViolationWithTemplate("{origin_packet_shop_must_provided}")
                        .addPropertyNode("originWarehouseId")
                        .addConstraintViolation();
                valid = false;
            }
            return valid;
        }

        if (request.getOriginWarehouseId() == null) {
            context.buildConstraintViolationWithTemplate("{origin_packet_shop_must_provided}")
                    .addPropertyNode("originWarehouseId")
                    .addConstraintViolation();
            valid = false;
        }
        if (request.getDestinationWarehouseId() == null) {
            context.buildConstraintViolationWithTemplate("{destination_packet_shop_must_provided}")
                    .addPropertyNode("destinationWarehouseId")
                    .addConstraintViolation();
            valid = false;
        }


        return valid;
    }
}
