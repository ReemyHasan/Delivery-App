package com.qlc.modules.packet.dto.request;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.PackageShape;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.qlc.general.utils.PublicFunctions.getMessage;

public class CreatePackageValidator implements ConstraintValidator<ValidPackage, BasePackageRequest> {

    @Override
    public boolean isValid(BasePackageRequest request, ConstraintValidatorContext context) {
        boolean valid = true;

        context.disableDefaultConstraintViolation();

        // Validate shape-based dimensions
        if (PackageShape.BOX.name().equalsIgnoreCase(request.getPackageShape())) {
            if (request.getHeight() == null || request.getWidth() == null || request.getLength() == null
                    || request.getHeight() <= 0 || request.getWidth() <= 0 || request.getLength() <= 0) {
                context.buildConstraintViolationWithTemplate(getMessage("dimensions_required_for_box_packages"))
                        .addPropertyNode("width")
                        .addConstraintViolation();
                valid = false;

            }
        } else if (PackageShape.CYLINDRICAL.name().equalsIgnoreCase(request.getPackageShape())) {
            if (request.getRadius() == null || request.getHeight() == null
                    || request.getRadius() <= 0 || request.getHeight() <= 0) {
                context.buildConstraintViolationWithTemplate(getMessage("dimensions_required_for_cylindrical_packages"))
                        .addPropertyNode("radius")
                        .addConstraintViolation();
                valid = false;
            }
        }

        // Validate weight
        if (request.getWeight() == null || request.getWeight() <= 0) {
            context.buildConstraintViolationWithTemplate(getMessage("weight_must_provided_and_positive"))
                    .addPropertyNode("weight")

                    .addConstraintViolation();
            valid = false;
        }

        // Validate location fields
        if (request.getOriginGovernorateId() == null || request.getOriginCityId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("origin_governorate_and_city_must_provided"))
                    .addPropertyNode("origin_governorate_id")

                    .addConstraintViolation();
            valid = false;
        }

        if (request.getDestinationGovernorateId() == null || request.getDestinationCityId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("destination_governorate_and_city_must_provided"))
                    .addPropertyNode("destination_governorate_id")

                    .addConstraintViolation();
            valid = false;
        }

        if (request.getOriginWarehouseId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("origin_packet_shop_must_provided"))
                    .addPropertyNode("origin_warehouse_id")

                    .addConstraintViolation();
            valid = false;
        }

        if (request.getDestinationWarehouseId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("destination_packet_shop_must_provided"))
                    .addPropertyNode("destination_warehouse_id")

                    .addConstraintViolation();
            valid = false;
        }

        // Validate TO_DOOR delivery type
        if (DeliveryType.RECEIVER_TO_DOOR.name().equalsIgnoreCase(request.getDeliveryType())) {
            if (request.getLastDestinationLatitude() == null || request.getLastDestinationLongitude() == null) {
                context.buildConstraintViolationWithTemplate(getMessage("destination_coordinates_required_for_to_door_delivery"))
                        .addPropertyNode("delivery_type")
                        .addConstraintViolation();
                valid = false;
            }
        }

        if (DeliveryType.SENDER_TO_DOOR.name().equalsIgnoreCase(request.getDeliveryType())) {
            if (request.getPickupLatitude() == null || request.getPickupLongitude() == null) {
                context.buildConstraintViolationWithTemplate(getMessage("pick_up_coordinates_required_for_to_door_delivery"))
                        .addPropertyNode("delivery_type")

                        .addConstraintViolation();
                valid = false;
            }
        }


        if (DeliveryType.DOOR_TO_DOOR.name().equalsIgnoreCase(request.getDeliveryType())) {
            if (request.getPickupLatitude() == null || request.getPickupLongitude() == null) {
                context.buildConstraintViolationWithTemplate(getMessage("pick_up_coordinates_required_for_to_door_delivery"))
                        .addPropertyNode("delivery_type")

                        .addConstraintViolation();
                valid = false;
            }

            if (request.getLastDestinationLatitude() == null || request.getLastDestinationLongitude() == null) {
                context.buildConstraintViolationWithTemplate(getMessage("destination_coordinates_required_for_to_door_delivery"))
                        .addPropertyNode("delivery_type")

                        .addConstraintViolation();
                valid = false;
            }

        }

        return valid;
    }
}
