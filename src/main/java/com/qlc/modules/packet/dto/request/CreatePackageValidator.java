package com.qlc.modules.packet.dto.request;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.PackageShape;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.qlc.general.utils.PublicFunctions.getMessage;

public class CreatePackageValidator implements ConstraintValidator<ValidPackage, CreatePackageRequest> {

    @Override
    public boolean isValid(CreatePackageRequest request, ConstraintValidatorContext context) {
        boolean valid = true;

        context.disableDefaultConstraintViolation();

        // Validate shape-based dimensions
        if (PackageShape.BOX.name().equalsIgnoreCase(request.getPackageShape())) {
            if (request.getHeight() == null || request.getWidth() == null || request.getLength() == null) {
                context.buildConstraintViolationWithTemplate(getMessage("dimensions_required_for_box_packages"))
                        .addConstraintViolation();
                valid = false;
            }
        } else if (PackageShape.CYLINDRICAL.name().equalsIgnoreCase(request.getPackageShape())) {
            if (request.getRadius() == null || request.getHeight() == null) {
                context.buildConstraintViolationWithTemplate(getMessage("dimensions_required_for_cylindrical_packages"))
                        .addConstraintViolation();
                valid = false;
            }
        }

        // Validate weight
        if (request.getWeight() == null || request.getWeight() <= 0) {
            context.buildConstraintViolationWithTemplate(getMessage("weight_must_provided_and_positive"))
                    .addConstraintViolation();
            valid = false;
        }

        // Validate location fields
        if (request.getOriginGovernorateId() == null || request.getOriginCityId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("origin_governorate_and_city_must_provided"))
                    .addConstraintViolation();
            valid = false;
        }

        if (request.getDestinationGovernorateId() == null || request.getDestinationCityId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("destination_governorate_and_city_must_provided"))
                    .addConstraintViolation();
            valid = false;
        }

        // Validate TO_DOOR delivery type
        if (DeliveryType.LAND_TO_DOOR.name().equalsIgnoreCase(request.getDeliveryType())) {
            if (request.getLastDestinationLatitude() == null || request.getLastDestinationLongitude() == null) {
                context.buildConstraintViolationWithTemplate(getMessage("destination_coordinates_required_for_to_door_delivery"))
                        .addConstraintViolation();
                valid = false;
            }
        }

        return valid;
    }
}
