package com.qlc.modules.employee.service;

import com.qlc.general.enums.Language;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.shared.dto.request.ChangeLanguageRequest;
import com.qlc.modules.shared.dto.request.ProfileImageRequest;
import com.qlc.modules.client.mapper.ClientMapper;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.repository.EmployeeRepository;
import com.qlc.modules.shared.service.ResourcesService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class EmployeeDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final ClientMapper clientMapper;
    private final ReferenceResolver referenceResolver;
    private final MediaService mediaService;
    private final ResourcesService resourcesService;

    public EmployeeDetailsService(EmployeeRepository employeeRepository, ClientMapper clientMapper, ReferenceResolver referenceResolver, MediaService mediaService, ResourcesService resourcesService) {
        this.employeeRepository = employeeRepository;
        this.clientMapper = clientMapper;
        this.referenceResolver = referenceResolver;
        this.mediaService = mediaService;
        this.resourcesService = resourcesService;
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
}
