package com.qlc.modules.client.dto.request;

import com.qlc.general.enums.Gender;
import com.qlc.general.utils.validation.EnumValue;
import com.qlc.general.utils.validation.FileConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

import static com.qlc.general.constants.Constants.MAX_NATIONAL_ID_FILE_SIZE_BYTES;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompleteProfileRequest {

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Size(min = 2, max = 30, message = "{size.name}")
    private String full_name;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Size(min = 2, max = 30, message = "{size.name}")
    private String national_id;



    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = Gender.class)
    @NotBlank(message = "{field.not_blank}")
    private String gender;

    @NotNull(message = "{field.not_blank}")
    private LocalDate birth_date;

    @NotNull(message = "{field.not_blank}")
    @FileConstraint(maxSize = MAX_NATIONAL_ID_FILE_SIZE_BYTES)
    private MultipartFile front_view_national_id_image;

    @NotNull(message = "{field.not_blank}")
    @FileConstraint(maxSize = MAX_NATIONAL_ID_FILE_SIZE_BYTES)
    private MultipartFile back_view_national_id_image;

    @NotNull(message = "{field.not_blank}")
    private Long governorate_id;

    @NotNull(message = "{field.not_blank}")
    private Long city_id;

}
