package com.qlc.modules.client.dto.request;

import com.qlc.general.enums.Gender;
import com.qlc.general.utils.validation.EnumValue;
import com.qlc.general.utils.validation.FileConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

import static com.qlc.general.constants.Constants.MAX_NATIONAL_ID_FILE_SIZE_BYTES;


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

    public CompleteProfileRequest(String full_name, String national_id, String gender, LocalDate birth_date, MultipartFile front_view_national_id_image, MultipartFile back_view_national_id_image, Long governorate_id, Long city_id) {
        this.full_name = full_name;
        this.national_id = national_id;
        this.gender = gender;
        this.birth_date = birth_date;
        this.front_view_national_id_image = front_view_national_id_image;
        this.back_view_national_id_image = back_view_national_id_image;
        this.governorate_id = governorate_id;
        this.city_id = city_id;
    }

    public CompleteProfileRequest() {
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getNational_id() {
        return national_id;
    }

    public void setNational_id(String national_id) {
        this.national_id = national_id;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirth_date() {
        return birth_date;
    }

    public void setBirth_date(LocalDate birth_date) {
        this.birth_date = birth_date;
    }

    public MultipartFile getFront_view_national_id_image() {
        return front_view_national_id_image;
    }

    public void setFront_view_national_id_image(MultipartFile front_view_national_id_image) {
        this.front_view_national_id_image = front_view_national_id_image;
    }

    public MultipartFile getBack_view_national_id_image() {
        return back_view_national_id_image;
    }

    public void setBack_view_national_id_image(MultipartFile back_view_national_id_image) {
        this.back_view_national_id_image = back_view_national_id_image;
    }

    public Long getGovernorate_id() {
        return governorate_id;
    }

    public void setGovernorate_id(Long governorate_id) {
        this.governorate_id = governorate_id;
    }

    public Long getCity_id() {
        return city_id;
    }

    public void setCity_id(Long city_id) {
        this.city_id = city_id;
    }
}
