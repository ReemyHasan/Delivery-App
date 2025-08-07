package com.qlc.modules.client.mapper;

import com.qlc.infrastructure.service.MediaService;
import com.qlc.modules.client.dto.response.ClientDTO;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.shared.mapper.CityMapper;
import com.qlc.modules.shared.mapper.GovernorateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientMapper {

    private final CityMapper cityMapper;
    private final GovernorateMapper governorateMapper;
    private final MediaService mediaService;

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
                client.getGovernorate() == null ? null : governorateMapper.toDto(client.getGovernorate()),
                client.getCity() == null ? null : cityMapper.toDto(client.getCity()),
                client.getHomeAddress(),
                client.getCreatedAt(),
                mediaService.getPublicUrl(client.getProfileImage()),
//                mediaService.getPublicUrl(client.getFrontViewNationalIdImage()),
//                mediaService.getPublicUrl(client.getBackViewNationalIdImage()),
                client.getIsComplete(),
                client.getProfileReviewStatus()
        );
    }
}