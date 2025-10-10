package com.employee.modules.employee.service;

import com.employee.general.enums.ActorType;
import com.employee.general.enums.Language;
import com.employee.infrastructure.service.MediaService;
import com.employee.modules.employee.dto.response.EmployeeDTO;
import com.employee.modules.employee.mapper.EmployeeMapper;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.repository.EmployeeRepository;
import com.employee.modules.shared.dto.request.ChangeLanguageRequest;
import com.employee.modules.shared.dto.request.ProfileImageRequest;
import com.employee.modules.shared.dto.response.NotificationDto;
import com.employee.modules.shared.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class EmployeeDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final MediaService mediaService;
    private final EmployeeMapper employeeMapper;
    private final NotificationService notificationService;

    public EmployeeDetailsService(EmployeeRepository employeeRepository, MediaService mediaService, EmployeeMapper employeeMapper, NotificationService notificationService) {
        this.employeeRepository = employeeRepository;
        this.mediaService = mediaService;
        this.employeeMapper = employeeMapper;
        this.notificationService = notificationService;
    }


    public EmployeeDTO getMyProfile(Employee employee){
        return employeeMapper.toDto(employee);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return employeeRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("employee.not_found")));
    }


    public Employee findByPhoneNumber(String phoneNumber) {
        return employeeRepository.findByPhoneNumberAndDeletedAtIsNull(phoneNumber)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("employee.not_found")));

    }

    public Employee findByPhoneNumberAcceptNull(String phoneNumber) {
        return employeeRepository.findByPhoneNumberAndDeletedAtIsNull(phoneNumber)
                .orElse(null);

    }

    public void save(Employee user) {
        employeeRepository.save(user);
    }


    public void setPreferredLanguage(ChangeLanguageRequest request, Employee employee) {


        if (request.getPreferredLanguage() != null) {
            employee.setPreferredLanguage(Language.valueOf(request.getPreferredLanguage()));
        }
        employeeRepository.save(employee);
    }


    public String updateProfileImage(Employee user, ProfileImageRequest request){

        MultipartFile file = request.getFile();
        if (user.getProfileImage() != null){
            mediaService.delete(user.getProfileImage());

        }
        String path = mediaService.storeFile("profile_images", file);

        user.setProfileImage(path);
        employeeRepository.save(user);

        return mediaService.getPublicUrl(user.getProfileImage());
    }

    public boolean hasPermission(Employee employee, String permissionName) {
        return employee.getRole() != null &&
                employee.getRole().getPermissions().stream()
                        .anyMatch(p -> p.getName().equalsIgnoreCase(permissionName));
    }

    public void validatePermission(Employee employee, String permissionName) {
        if (!hasPermission(employee, permissionName)) {
            throw new AccessDeniedException(
                    getMessage("you_do_not_have_permissions_to_do_this_action")
            );
        }
    }

    public Page<NotificationDto> getNotifications(Employee client, Pageable pageable){
        return notificationService.getNotifications(client.getId(), ActorType.EMPLOYEE,pageable);
    }

    public void markNotificationsRead(Employee client) {
        notificationService.markNotificationsRead(client.getId(), ActorType.EMPLOYEE);
    }

    public void clearNotifications(Employee client) {
        notificationService.clearNotifications(client.getId(), ActorType.EMPLOYEE);
    }

}
