package com.qlc.modules.employee.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.employee.dto.response.EmployeeDTO;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.shared.dto.request.ChangeLanguageRequest;
import com.qlc.modules.shared.dto.request.ProfileImageRequest;
import com.qlc.modules.shared.dto.response.ProfileImageDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Slf4j
@RestController
@RequiredArgsConstructor
@Validated
public class EmployeeProfileController {

    private final EmployeeDetailsService employeeDetailsService;

    @PostMapping(RouteConstants.EmployeeAuth.SET_PREFERRED_LANGUAGE)
    public ResponseEntity<ApiResponse<EmployeeDTO>> setPreferredLanguage(
            @Valid @RequestBody ChangeLanguageRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Employee employee = employeeDetailsService.findByPhoneNumber(userDetails.getUsername());

        employeeDetailsService.setPreferredLanguage(request, employee);

        String message = getMessage("profile.preferred_language_updated");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }


    @PostMapping(
            value = RouteConstants.EmployeeAuth.UPDATE_PROFILE_IMAGE,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProfileImageDTO>> updateProfileImage(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @ModelAttribute ProfileImageRequest request
    ) {

        Employee user = employeeDetailsService.findByPhoneNumber(userDetails.getUsername());

        String path = employeeDetailsService.updateProfileImage(user, request);

        String message = getMessage("user.update_image_successfully");

        return ResponseEntity.ok()
                .body(new ApiResponse<>(true, message, new ProfileImageDTO(path)));
    }
}
