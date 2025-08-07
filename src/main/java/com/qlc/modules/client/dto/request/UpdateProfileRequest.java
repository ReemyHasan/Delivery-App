package com.qlc.modules.client.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ValidateUpdateProfile
public class UpdateProfileRequest {

    private String phoneNumber;
    private String email;
    private Long governorateId;
    private Long cityId;
    private String homeAddress;

    @JsonIgnore
    private Long clientId;

}
