package com.qlc.modules.packet.dto.request;

import com.qlc.general.enums.DeliveryStatus;
import lombok.Data;

@Data
public class VerifyPackageRequest {
    private String status;
    private String reason;
}
