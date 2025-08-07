package com.qlc.modules.client.dto.response;

import com.qlc.modules.shared.dto.response.CityDTO;
import com.qlc.modules.shared.dto.response.GovernorateDTO;
import com.qlc.modules.shared.enums.ClientStatus;
import com.qlc.modules.shared.enums.Gender;
import com.qlc.modules.shared.enums.Language;
import com.qlc.modules.shared.enums.ProfileReviewStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ClientDTO {

    private Long id;
    private String fullName;
    private String nationalId;
    private String phoneNumber;
    private ClientStatus status;
    private Gender gender;
    private String email;
    private LocalDate birthDate;
    private Language preferredLanguage;
    private GovernorateDTO governorate;
    private CityDTO city;
    private String homeAddress;
    private LocalDateTime createdAt;


    private String profileImage;

//    private String frontViewNationalIdImage;
//    private String backViewNationalIdImage;


    private Boolean isComplete;
    private ProfileReviewStatus profileReviewStatus;


}
