package com.qlc.modules.client.service;

import com.qlc.general.enums.ActorType;
import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.client.event.CompleteProfileEvent;
import com.qlc.modules.shared.dto.request.ChangeLanguageRequest;
import com.qlc.modules.client.dto.request.CompleteProfileRequest;
import com.qlc.modules.shared.dto.request.ProfileImageRequest;
import com.qlc.modules.client.dto.request.UpdateProfileRequest;
import com.qlc.modules.client.dto.response.ClientDTO;
import com.qlc.modules.client.mapper.ClientMapper;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.repository.ClientRepository;
import com.qlc.general.enums.Gender;
import com.qlc.general.enums.Language;
import com.qlc.modules.client.model.ProfileReviewStatus;
import com.qlc.modules.shared.dto.response.NotificationDto;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import com.qlc.modules.shared.service.NotificationService;
import com.qlc.modules.shared.service.ResourcesService;
import com.qlc.general.utils.ReferenceResolver;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class ClientDetailsService implements UserDetailsService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final ReferenceResolver referenceResolver;
    private final MediaService mediaService;
    private final ResourcesService resourcesService;
    private final ApplicationEventPublisher eventPublisher;
    private final NotificationService notificationService;

    public ClientDetailsService(ClientRepository clientRepository, ClientMapper clientMapper, ReferenceResolver referenceResolver, MediaService mediaService, ResourcesService resourcesService, ApplicationEventPublisher eventPublisher, NotificationService notificationService) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.referenceResolver = referenceResolver;
        this.mediaService = mediaService;
        this.resourcesService = resourcesService;
        this.eventPublisher = eventPublisher;
        this.notificationService = notificationService;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));
    }


    public Client findByPhoneNumber(String phoneNumber) {
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(phoneNumber)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));

    }

    public Client findByPhoneNumberAcceptNull(String phoneNumber) {
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(phoneNumber)
                .orElse(null);

    }
    public Client findByID(Long id) {
        return clientRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));

    }

    public void save(Client user) {
         clientRepository.save(user);
    }

    @Transactional
    public ClientDTO updateProfile(UpdateProfileRequest request, Client client) {


        if (request.getFull_name() != null) {
            client.setFullName(request.getFull_name());
        }

        if (request.getGender() != null) {
            client.setGender(Gender.valueOf(request.getGender()));
        }


        if (request.getBirth_date() != null) {
            client.setBirthDate(request.getBirth_date());
        }

        if (request.getEmail() != null) {
            client.setEmail(request.getEmail());

        }

        if (request.getGovernorateId() != null) {
            client.setGovernorate(referenceResolver.resolve(Governorate.class, request.getGovernorateId()));

        }

        if (request.getCityId() != null) {
            City city = resourcesService.validateCityBelongsToGovernorate(request.getCityId(), request.getGovernorateId());
            client.setCity(city);

        }

        if (request.getHomeAddress() != null) {
            client.setHomeAddress(request.getHomeAddress());
        }

        if (client.hasCompletedProfile()) {
            client.setComplete(true);
            client.setProfileReviewStatus(ProfileReviewStatus.IN_REVIEW);
        } else {
            client.setComplete(false);
            client.setProfileReviewStatus(ProfileReviewStatus.PENDING);
        }

        clientRepository.save(client);
        return clientMapper.toDto(client);
    }



    public ClientDTO getMyProfile(Client client){
        return clientMapper.toDto(client);
    }

//    public GroupedNotificationsDto getMyNotificationSummary(Client client){
//        return notificationService.getGroupedNotifications(client.getId(), UserType.CLIENT.name());
//    }
//
//    public Page<NotificationDto> getNotificationGroup(Client client, String group, Pageable pageable){
//        return notificationService.getNotificationsByGroup(client.getId(), UserType.CLIENT.name(), group, pageable);
//    }

    public Page<NotificationDto> getNotifications(Client client,  Pageable pageable){
        return notificationService.getNotifications(client.getId(), ActorType.CLIENT,pageable);
    }

    public void markNotificationsRead(Client client) {
        notificationService.markNotificationsRead(client.getId(), ActorType.CLIENT);
    }

    public void clearNotifications(Client client) {
        notificationService.clearNotifications(client.getId(), ActorType.CLIENT);
    }

    public void setPreferredLanguage(ChangeLanguageRequest request, Client client) {


        if (request.getPreferredLanguage() != null) {
            client.setPreferredLanguage(Language.valueOf(request.getPreferredLanguage()));
        }
        clientRepository.save(client);
    }



    @Transactional
    public ClientDTO completeProfile(CompleteProfileRequest request, Client client) throws BadRequestException {

        if (request.getFull_name() != null) {
            client.setFullName(request.getFull_name());
        }

        if (request.getNational_id() != null) {
            client.setNationalId(request.getNational_id());
        }

        if (request.getGender() != null) {
            client.setGender(Gender.valueOf(request.getGender()));
        }


        if (request.getBirth_date() != null) {
            client.setBirthDate(request.getBirth_date());
        }

        if (request.getGovernorate_id() != null) {
            boolean gvtExists = resourcesService.getAllGovernorates().stream()
                    .anyMatch(gvt -> gvt.getId().equals(request.getGovernorate_id()));
            if (!gvtExists) {
                throw new BadRequestException(getMessage("governorate.not_exist"));

            }
            client.setGovernorate(referenceResolver.resolve(Governorate.class, request.getGovernorate_id()));

        }

        if (request.getCity_id() != null) {
            City city = resourcesService.validateCityBelongsToGovernorate(request.getCity_id(), request.getGovernorate_id());
            client.setCity(city);

        }


        if (request.getFront_view_national_id_image() != null) {
            MultipartFile file1 = request.getFront_view_national_id_image();
            String path = mediaService.storeFile("profile_images", file1);

            client.setFrontViewNationalIdImage(path);
        }

        if (request.getBack_view_national_id_image() != null) {
            MultipartFile file2 = request.getBack_view_national_id_image();
            String path = mediaService.storeFile("profile_images", file2);

            client.setBackViewNationalIdImage(path);
        }

        if (client.hasCompletedProfile()) {
            client.setComplete(true);
            client.setProfileReviewStatus(ProfileReviewStatus.IN_REVIEW);
        } else {
            client.setComplete(false);
            client.setProfileReviewStatus(ProfileReviewStatus.PENDING);
        }

        clientRepository.save(client);

        eventPublisher.publishEvent(new CompleteProfileEvent(this, client,client.getFcmToken() ));

        return clientMapper.toDto(client);
    }


    public void deleteAccount(Client user) {
        user.setDeletedAt(LocalDateTime.now());
        clientRepository.save(user);
    }

    public String updateProfileImage(Client user, ProfileImageRequest request){

        MultipartFile file = request.getFile();
        if (user.getProfileImage() != null){
            mediaService.delete(user.getProfileImage());

        }
        String path = mediaService.storeFile("profile_images", file);

        user.setProfileImage(path);
        clientRepository.save(user);

        return mediaService.getPublicUrl(user.getProfileImage());
    }
}