package com.qlc.modules.shared.utils.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public class FileValidator implements ConstraintValidator<FileConstraint, MultipartFile> {

    private List<String> allowedTypes;
    private long maxSize;

    @Override
    public void initialize(FileConstraint constraintAnnotation) {
        this.allowedTypes = List.of(constraintAnnotation.allowedTypes());
        this.maxSize = constraintAnnotation.maxSize();
    }


    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) {
//            context.disableDefaultConstraintViolation();
//            context.buildConstraintViolationWithTemplate("{file.invalid}")
//                    .addConstraintViolation();
//            return false;
            return true;
        }

        if (file.getSize() > maxSize) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("{file.too_large}")
                    .addConstraintViolation();
            return false;
        }

        if (!allowedTypes.contains(file.getContentType())) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("{file.not_allowed_type}")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}