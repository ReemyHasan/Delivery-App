package com.qlc.modules.packet.dto.request.PackageValidationRules;

import com.qlc.general.enums.PackageShape;
import com.qlc.modules.packet.dto.request.PackageDimensionAware;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.qlc.general.utils.PublicFunctions.getMessage;

public class PackageDimensionsValidator implements ConstraintValidator<ValidPackageDimensions, PackageDimensionAware> {

    @Override
    public boolean isValid(PackageDimensionAware pkg, ConstraintValidatorContext context) {
        if (pkg == null) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        String shape = pkg.getPackageShape();

        if (PackageShape.BOX.name().equalsIgnoreCase(pkg.getPackageShape())) {
            if (pkg.getHeight() == null || pkg.getWidth() == null || pkg.getLength() == null
                    || pkg.getHeight() <= 0 || pkg.getWidth() <= 0 || pkg.getLength() <= 0) {
                context.buildConstraintViolationWithTemplate(getMessage("dimensions_required_for_box_packages"))
                        .addPropertyNode("width")
                        .addConstraintViolation();

                valid = false;
            }
        } else if (PackageShape.CYLINDRICAL.name().equalsIgnoreCase(pkg.getPackageShape())) {
            if (pkg.getRadius() == null || pkg.getHeight() == null
                    || pkg.getRadius() <= 0 || pkg.getHeight() <= 0) {
                context.buildConstraintViolationWithTemplate(getMessage("dimensions_required_for_cylindrical_packages"))
                        .addPropertyNode("radius")
                        .addConstraintViolation();

                valid = false;

            }
        }

        // Validate weight
        if (pkg.getWeight() == null || pkg.getWeight() <= 0) {
            context.buildConstraintViolationWithTemplate(getMessage("weight_must_provided_and_positive"))
                    .addPropertyNode("weight")
                    .addConstraintViolation();
            valid = false;

        }


        return valid;
    }
}
