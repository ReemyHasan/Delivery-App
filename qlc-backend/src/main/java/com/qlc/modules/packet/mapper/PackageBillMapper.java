package com.qlc.modules.packet.mapper;

import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.packet.model.PackageEntity;
import org.springframework.stereotype.Component;

@Component
public class PackageBillMapper {

    public static PackageBillDTO toDto(PackageEntity packageEntity) {
        return new PackageBillDTO(
        );
    }
}
