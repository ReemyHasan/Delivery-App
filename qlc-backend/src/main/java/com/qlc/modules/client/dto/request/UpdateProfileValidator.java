package com.qlc.modules.client.dto.request;

import com.qlc.general.enums.Gender;
import com.qlc.modules.client.repository.ClientRepository;
import com.qlc.modules.shared.service.ResourcesService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;


@Component
public class UpdateProfileValidator implements ConstraintValidator<ValidateUpdateProfile, UpdateProfileRequest> {

    private final ClientRepository clientRepository;
    private final ResourcesService resourcesService;

    public UpdateProfileValidator(ClientRepository clientRepository, ResourcesService resourcesService) {
        this.clientRepository = clientRepository;
        this.resourcesService = resourcesService;
    }

    @Override
    public boolean isValid(UpdateProfileRequest req, ConstraintValidatorContext ctx) {
        boolean valid = true;
        ctx.disableDefaultConstraintViolation();


//        if (req.getPhoneNumber() != null) {
//            boolean phoneExists = clientRepository.existsByPhoneNumberAndDeletedAtIsNullAndIdNot(
//                    req.getPhoneNumber(), req.getClientId()
//            );
//
//            if (phoneExists) {
//                ctx.buildConstraintViolationWithTemplate("{unique.phone_number}")
//                        .addPropertyNode("phoneNumber").addConstraintViolation();
//                valid = false;
//            }
//            if (!req.getPhoneNumber().matches("^\\+963[936485][0-9]{8}$")) {
//                ctx.buildConstraintViolationWithTemplate("{pattern.phone_number}")
//                        .addPropertyNode("phoneNumber").addConstraintViolation();
//                valid = false;
//            }
//        }


        // email format
        if (req.getEmail() != null && !req.getEmail().matches("^[^@\\s]+@[^@\\s\\.]+\\.[^@\\.\\s]+$")) {
            ctx.buildConstraintViolationWithTemplate("invalid_email_address")
                    .addPropertyNode("email").addConstraintViolation();
            valid = false;
        }

        if (req.getGovernorateId() != null) {
            boolean gvtExists = resourcesService.getAllGovernorates().stream()
                    .anyMatch(gvt -> gvt.getId().equals(req.getGovernorateId()));
            if (!gvtExists) {
                ctx.buildConstraintViolationWithTemplate("{governorate.not_exists}")
                        .addPropertyNode("governorateId").addConstraintViolation();
                valid = false;
            }
        }

        if (req.getCityId() != null) {

            boolean cityExists = resourcesService.getAllCities().stream()
                    .anyMatch(city -> city.getId().equals(req.getCityId()));
            if (!cityExists) {
                ctx.buildConstraintViolationWithTemplate("{city.not_exists}")
                        .addPropertyNode("cityId").addConstraintViolation();
                valid = false;
            }
        }

        if (req.getGender() != null) {
            try {
                Gender.valueOf(req.getGender().toUpperCase()); // validate against enum
            } catch (IllegalArgumentException ex) {
                ctx.buildConstraintViolationWithTemplate("{enum.invalid}")
                        .addPropertyNode("gender")
                        .addConstraintViolation();
                valid = false;
            }
        }

        return valid;
    }
}