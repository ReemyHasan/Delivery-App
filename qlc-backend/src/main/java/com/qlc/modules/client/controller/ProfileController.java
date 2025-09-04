package com.qlc.modules.client.controller;

import com.qlc.general.utils.PaginatedResponse;
import com.qlc.modules.client.dto.request.ToggleAllNotificationRequest;
import com.qlc.modules.client.dto.request.ToggleNotificationRequest;
import com.qlc.modules.client.dto.response.NotificationPreferenceDTO;
import com.qlc.modules.shared.dto.request.ChangeLanguageRequest;
import com.qlc.modules.client.dto.request.CompleteProfileRequest;
import com.qlc.modules.shared.dto.request.ProfileImageRequest;
import com.qlc.modules.client.dto.request.UpdateProfileRequest;
import com.qlc.modules.client.dto.response.ClientDTO;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.general.constants.RouteConstants;
import com.qlc.modules.shared.dto.response.GroupedNotificationsDto;
import com.qlc.modules.shared.dto.response.NotificationDto;
import com.qlc.modules.shared.dto.response.ProfileImageDTO;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.shared.service.NotificationPreferenceService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

import static com.qlc.general.constants.Constants.DEFAULT_PAGE_SIZE;
import static com.qlc.general.utils.PublicFunctions.getMessage;

@Slf4j
@RestController
@RequiredArgsConstructor
@Validated
public class ProfileController {

    private final ClientDetailsService clientDetailsService;
    private final NotificationPreferenceService notificationPreferenceService;

    @Autowired
    private Validator validator;


    @GetMapping(value = RouteConstants.CLientAuth.GET_PROFILE)
    public ResponseEntity<ApiResponse<ClientDTO>> getProfile(
            @AuthenticationPrincipal Client client){

        ClientDTO clientDTO = clientDetailsService.getMyProfile(client);
        return ResponseEntity.ok(new ApiResponse<>(true, "", clientDTO));
    }

//    @GetMapping(value = RouteConstants.CLientAuth.NOTIFICATION_PAGE)
//    public ResponseEntity<ApiResponse<GroupedNotificationsDto>> getMyNotificationSummary(
//            @AuthenticationPrincipal Client client){
//
//        GroupedNotificationsDto groupedNotificationsDto = clientDetailsService.getMyNotificationSummary(client);
//        return ResponseEntity.ok(new ApiResponse<>(true, "", groupedNotificationsDto));
//    }

//    @GetMapping(value = RouteConstants.CLientAuth.NOTIFICATION_DETAILS)
//    public ResponseEntity<ApiResponse<PaginatedResponse<NotificationDto>>> getNotificationGroup(
//            @AuthenticationPrincipal Client client,
//            @RequestParam(defaultValue = "0") int page,
//            @PathVariable String group){
//        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE);
//        Page<NotificationDto> responsePage = clientDetailsService.getNotificationGroup(client, group, pageable);
//
//        PaginatedResponse<NotificationDto> paginatedResponse = new PaginatedResponse<>(
//                responsePage.getContent(),
//                responsePage.getNumber(),
//                responsePage.getSize(),
//                responsePage.getTotalElements(),
//                responsePage.getTotalPages()
//        );
//        return ResponseEntity.ok(new ApiResponse<>(true, "", paginatedResponse));
//    }

    @GetMapping(value = RouteConstants.CLientAuth.NOTIFICATION_PAGE)
    public ResponseEntity<ApiResponse<PaginatedResponse<NotificationDto>>>  getNotification(
            @AuthenticationPrincipal Client client,
            @PageableDefault(size = 10) final Pageable pageable){

        Page<NotificationDto> responsePage = clientDetailsService.getNotifications(client, pageable);
        PaginatedResponse<NotificationDto> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "", paginatedResponse));
    }

    @PostMapping(value = RouteConstants.CLientAuth.MARK_NOTIFICATIONS_READ)
    public ResponseEntity<ApiResponse<PaginatedResponse<NotificationDto>>>  markNotificationsRead(
            @AuthenticationPrincipal Client client,
            @PageableDefault(size = 10) final Pageable pageable){
        clientDetailsService.markNotificationsRead(client);
        // to return notifications on the page where user is
        Page<NotificationDto> responsePage = clientDetailsService.getNotifications(client, pageable);
        PaginatedResponse<NotificationDto> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "", paginatedResponse));
    }

    @PostMapping(value = RouteConstants.CLientAuth.CLEAR_NOTIFICATIONS)
    public ResponseEntity<ApiResponse<PaginatedResponse<NotificationDto>>>  clearNotifications(
            @AuthenticationPrincipal Client client,
            @PageableDefault(size = 10) final Pageable pageable){
        clientDetailsService.clearNotifications(client);
        // to return empty notification list
        Page<NotificationDto> responsePage = clientDetailsService.getNotifications(client, pageable);
        PaginatedResponse<NotificationDto> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "", paginatedResponse));
    }

    @PostMapping(value = RouteConstants.CLientAuth.UPDATE_PROFILE)
    public ResponseEntity<ApiResponse<ClientDTO>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal Client client) throws BadRequestException {


        request.setClientId(client.getId());

        Set<ConstraintViolation<UpdateProfileRequest>> violations =
                validator.validate(request);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        ClientDTO clientDTO = clientDetailsService.updateProfile(request, client);

        String message = getMessage("profile.updated");
        return ResponseEntity.ok(new ApiResponse<>(true, message, clientDTO));
    }

    @PostMapping(value = RouteConstants.CLientAuth.COMPLETE_PROFILE)
    public ResponseEntity<ApiResponse<ClientDTO>> completeProfile(
            @Valid @ModelAttribute CompleteProfileRequest request,
            @AuthenticationPrincipal Client client) throws BadRequestException {

        ClientDTO clientDTO = clientDetailsService.completeProfile(request, client);

        String message = getMessage("profile.completed_need_admin_review");
        return ResponseEntity.ok(new ApiResponse<>(true, message, clientDTO));
    }

    @PostMapping(RouteConstants.CLientAuth.SET_PREFERRED_LANGUAGE)
    public ResponseEntity<ApiResponse<ClientDTO>> setPreferredLanguage(
            @Valid @RequestBody ChangeLanguageRequest request,
            @AuthenticationPrincipal Client client) {

        clientDetailsService.setPreferredLanguage(request, client);

        String message = getMessage("profile.preferred_language_updated");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    @PostMapping(RouteConstants.CLientAuth.DELETE_ACCOUNT)
    public ResponseEntity<ApiResponse<Void>> deleteAccount(@AuthenticationPrincipal Client client
    ) {

        clientDetailsService.deleteAccount(client);


        String message = getMessage("delete_account_success");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));


    }

    @PostMapping(
            value = RouteConstants.CLientAuth.UPDATE_PROFILE_IMAGE,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProfileImageDTO>> updateProfileImage(
            @AuthenticationPrincipal Client client,
            @Valid @ModelAttribute ProfileImageRequest request
    ) {


        String path = clientDetailsService.updateProfileImage(client, request);

        String message = getMessage("user.update_image_successfully");

        return ResponseEntity.ok()
                .body(new ApiResponse<>(true, message, new ProfileImageDTO(path)));
    }

    @GetMapping(value = RouteConstants.CLientAuth.GET_NOTIFICATION_PREFERENCES)
    public ResponseEntity<ApiResponse<List<NotificationPreferenceDTO>>> getNotificationPreferences
            (@AuthenticationPrincipal Client client){
        List<NotificationPreferenceDTO> preferencesDTO = notificationPreferenceService.getPreferences(client);

        return ResponseEntity.ok(new ApiResponse<>(true, "", preferencesDTO));
    }

    @PostMapping(value = RouteConstants.CLientAuth.TOGGLE_NOTIFICATION_PREFERENCE)
    public ResponseEntity<ApiResponse<NotificationPreferenceDTO>> toggleNotificationPreference(
            @Valid @RequestBody ToggleNotificationRequest request,
            @AuthenticationPrincipal Client client) throws BadRequestException {



        NotificationPreferenceDTO preferencesDTO = notificationPreferenceService.togglePreference(request, client);

        String message = getMessage("profile.updated");
        return ResponseEntity.ok(new ApiResponse<>(true, message, preferencesDTO));
    }

    @PostMapping(value = RouteConstants.CLientAuth.TOGGLE_ALL_NOTIFICATION_PREFERENCE)
    public ResponseEntity<ApiResponse<List<NotificationPreferenceDTO>>> toggleAllNotificationPreference(
            @Valid @RequestBody ToggleAllNotificationRequest request,
            @AuthenticationPrincipal Client client) throws BadRequestException {
        List<NotificationPreferenceDTO> preferencesDTO = notificationPreferenceService.toggleAllNotifications(request, client);

        String message = getMessage("profile.updated");
        return ResponseEntity.ok(new ApiResponse<>(true, message, preferencesDTO));
    }


}
