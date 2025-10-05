package com.employee.modules.client.mapper;

import com.employee.infrastructure.service.MediaService;
import com.employee.modules.client.dto.response.ClientDTO;
import com.employee.modules.client.dto.response.EmployeeClientResponse;
import com.employee.modules.client.model.Client;
import com.employee.modules.shared.mapper.CityMapper;
import com.employee.modules.shared.mapper.GovernorateMapper;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    private final MediaService mediaService;

    public ClientMapper(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    public ClientDTO toDto(Client client) {
        return new ClientDTO(client.getId(),
                client.getFullName(),
                client.getNationalId(),
                client.getPhoneNumber(),
                client.getStatus(),
                client.getGender(),
                client.getEmail(),
                client.getBirthDate(),
                client.getPreferredLanguage(),
                client.getGovernorate() == null ? null : GovernorateMapper.toDto(client.getGovernorate()),
                client.getCity() == null ? null : CityMapper.toDto(client.getCity()),
                client.getHomeAddress(),
                client.getCreatedAt(),
                mediaService.getPublicUrl(client.getProfileImage()),
//                mediaService.getPublicUrl(client.getFrontViewNationalIdImage()),
//                mediaService.getPublicUrl(client.getBackViewNationalIdImage()),
                client.getComplete(),
                client.getProfileReviewStatus(),
                client.getFcmToken()
        );
    }


    public EmployeeClientResponse toEmployeeDto(Client client) {
        return new EmployeeClientResponse(client.getId(),
                client.getFullName(),
                client.getNationalId(),
                client.getPhoneNumber(),
                client.getStatus(),
                client.getGender(),
                client.getEmail(),
                client.getBirthDate(),
                client.getPreferredLanguage(),
                client.getGovernorate() == null ? null : GovernorateMapper.toDto(client.getGovernorate()),
                client.getCity() == null ? null : CityMapper.toDto(client.getCity()),
                client.getHomeAddress(),
                client.getCreatedAt(),
                mediaService.getPublicUrl(client.getProfileImage()),
                mediaService.getPublicUrl(client.getFrontViewNationalIdImage()),
                mediaService.getPublicUrl(client.getBackViewNationalIdImage()),
                client.getComplete(),
                client.getProfileReviewStatus(),
                client.getRejectionReason()
        );
    }
}