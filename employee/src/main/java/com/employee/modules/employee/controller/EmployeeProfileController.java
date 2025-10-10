package com.employee.modules.employee.controller;

import com.employee.general.constants.RouteConstants;
import com.employee.general.response.ApiResponse;
import com.employee.general.utils.PaginatedResponse;
import com.employee.modules.employee.dto.response.EmployeeDTO;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.service.EmployeeDetailsService;
import com.employee.modules.shared.dto.request.ChangeLanguageRequest;
import com.employee.modules.shared.dto.request.ProfileImageRequest;
import com.employee.modules.shared.dto.response.NotificationDto;
import com.employee.modules.shared.dto.response.ProfileImageDTO;
import com.employee.modules.shared.service.NotificationPreferenceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.employee.general.constants.Constants.DEFAULT_PAGE_SIZE;
import static com.employee.general.utils.PublicFunctions.getMessage;

@RestController
@Validated
public class EmployeeProfileController {

    private final EmployeeDetailsService employeeDetailsService;
    @Autowired
    private NotificationPreferenceService notificationPreferenceService;

    public EmployeeProfileController(EmployeeDetailsService employeeDetailsService) {
        this.employeeDetailsService = employeeDetailsService;
    }

    @GetMapping(value = RouteConstants.EmployeeAuth.GET_PROFILE)
    public ResponseEntity<ApiResponse<EmployeeDTO>> getProfile(
            @AuthenticationPrincipal Employee employee){

        EmployeeDTO employeeDTO = employeeDetailsService.getMyProfile(employee);
        return ResponseEntity.ok(new ApiResponse<>(true, "", employeeDTO));
    }

    @PostMapping(RouteConstants.EmployeeAuth.SET_PREFERRED_LANGUAGE)
    public ResponseEntity<ApiResponse<EmployeeDTO>> setPreferredLanguage(
            @Valid @RequestBody ChangeLanguageRequest request,
            @AuthenticationPrincipal Employee employee) {

        employeeDetailsService.setPreferredLanguage(request, employee);

        String message = getMessage("profile.preferred_language_updated");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }


    @PostMapping(
            value = RouteConstants.EmployeeAuth.UPDATE_PROFILE_IMAGE,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProfileImageDTO>> updateProfileImage(
            @AuthenticationPrincipal Employee employee,
            @Valid @ModelAttribute ProfileImageRequest request
    ) {


        String path = employeeDetailsService.updateProfileImage(employee, request);

        String message = getMessage("user.update_image_successfully");

        return ResponseEntity.ok()
                .body(new ApiResponse<>(true, message, new ProfileImageDTO(path)));
    }



    @GetMapping(value = RouteConstants.EmployeeAuth.NOTIFICATION_PAGE)
    public ResponseEntity<ApiResponse<PaginatedResponse<NotificationDto>>>  getNotification(
            @AuthenticationPrincipal Employee employee,
            @RequestParam(defaultValue = "0") int page){

        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE);
        Page<NotificationDto> responsePage = employeeDetailsService.getNotifications(employee, pageable);
        PaginatedResponse<NotificationDto> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "", paginatedResponse));
    }

    @PatchMapping(value = RouteConstants.EmployeeAuth.MARK_NOTIFICATIONS_READ)
    public ResponseEntity<ApiResponse<Void>>  markNotificationsRead(
            @AuthenticationPrincipal Employee employee){
        employeeDetailsService.markNotificationsRead(employee);
        String message = getMessage("notifications.marked_as_read");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    @PatchMapping(value = RouteConstants.EmployeeAuth.CLEAR_NOTIFICATIONS)
    public ResponseEntity<ApiResponse<Void>>  clearNotifications(
            @AuthenticationPrincipal Employee employee){
        employeeDetailsService.clearNotifications(employee);
        String message = getMessage("notifications.cleared");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }
}
