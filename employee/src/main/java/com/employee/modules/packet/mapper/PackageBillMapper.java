package com.employee.modules.packet.mapper;

import com.employee.modules.packet.dto.response.PackageBillDTO;
import com.employee.modules.packet.model.PackageEntity;
import org.springframework.stereotype.Component;

@Component
public class PackageBillMapper {

    public static PackageBillDTO toDto(PackageEntity packageEntity) {
        return new PackageBillDTO(
        );
    }
}
