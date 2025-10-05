package com.employee.modules.packet.dto.request.PackageValidationRules;

import com.employee.general.enums.PackageShape;
import com.employee.modules.packet.dto.request.PackageDimensionAware;
import com.employee.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.employee.general.utils.PublicFunctions.getMessage;

public class PackageDimensionsValidator implements ConstraintValidator<ValidPackageDimensions, PackageDimensionAware> {

    @Override
    public boolean isValid(PackageDimensionAware pkg, ConstraintValidatorContext context) {
        if (pkg == null) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        String shape = pkg.getPackageShape();

        if (PackageShape.BOX.name().equalsIgnoreCase(shape)) {
            // Individual field checks for Box
            if (pkg.getHeight() == null) {
                addViolation(context, "height", getMessage("height_required"));
                valid = false;
            } else if (pkg.getHeight() <= 0) {
                addViolation(context, "height", getMessage("height_must_be_positive"));
                valid = false;
            }

            if (pkg.getWidth() == null) {
                addViolation(context, "width", getMessage("width_required"));
                valid = false;
            } else if (pkg.getWidth() <= 0) {
                addViolation(context, "width", getMessage("width_must_be_positive"));
                valid = false;
            }

            if (pkg.getLength() == null) {
                addViolation(context, "length", getMessage("length_required"));
                valid = false;
            } else if (pkg.getLength() <= 0) {
                addViolation(context, "length", getMessage("length_must_be_positive"));
                valid = false;
            }
        }
        else if (PackageShape.CYLINDRICAL.name().equalsIgnoreCase(shape)) {
            // Individual field checks for Cylindrical
            if (pkg.getRadius() == null) {
                addViolation(context, "radius", getMessage("radius_required"));
                valid = false;
            } else if (pkg.getRadius() <= 0) {
                addViolation(context, "radius", getMessage("radius_must_be_positive"));
                valid = false;
            }

            if (pkg.getHeight() == null) {
                addViolation(context, "height", getMessage("height_required"));
                valid = false;
            } else if (pkg.getHeight() <= 0) {
                addViolation(context, "height", getMessage("height_must_be_positive"));
                valid = false;
            }
        }

        // Weight check for all packages
        if (pkg.getWeight() == null) {
            addViolation(context, "weight", getMessage("weight_required"));
            valid = false;
        } else if (pkg.getWeight() <= 0) {
            addViolation(context, "weight", getMessage("weight_must_be_positive"));
            valid = false;
        }


        return valid;
    }

    private void addViolation(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
