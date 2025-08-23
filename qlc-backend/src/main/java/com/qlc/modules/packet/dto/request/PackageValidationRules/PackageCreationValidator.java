package com.qlc.modules.packet.dto.request.PackageValidationRules;

import com.qlc.general.enums.PackageShape;
import com.qlc.modules.packet.dto.request.BasePackageRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.qlc.general.utils.PublicFunctions.getMessage;

public class PackageCreationValidator implements ConstraintValidator<ValidPackageDetails, BasePackageRequest> {

    @Override
    public boolean isValid(BasePackageRequest request, ConstraintValidatorContext context) {
        boolean valid = true;

        context.disableDefaultConstraintViolation();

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

        if (request.getOriginGovernorateId() == null || request.getOriginCityId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("origin_governorate_and_city_must_provided"))
                    .addPropertyNode("originGovernorateId")

                    .addConstraintViolation();
            valid = false;

        }

        if (request.getDestinationGovernorateId() == null || request.getDestinationCityId() == null) {
            context.buildConstraintViolationWithTemplate(getMessage("destination_governorate_and_city_must_provided"))
                    .addPropertyNode("destinationGovernorateId")

                    .addConstraintViolation();
            valid = false;

        }


        return valid;
    }
}
