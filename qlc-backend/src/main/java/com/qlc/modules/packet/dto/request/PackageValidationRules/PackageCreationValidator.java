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
