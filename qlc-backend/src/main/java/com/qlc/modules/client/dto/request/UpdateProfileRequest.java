package com.qlc.modules.client.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ValidateUpdateProfile
public class UpdateProfileRequest {

    private String full_name;
    private String gender;
    private LocalDate birth_date;

    private String email;
    private Long governorateId;
    private Long cityId;
    private String homeAddress;

    @JsonIgnore
    private Long clientId;

}
