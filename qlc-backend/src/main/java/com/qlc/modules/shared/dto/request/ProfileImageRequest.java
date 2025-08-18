package com.qlc.modules.shared.dto.request;

import com.qlc.general.utils.validation.FileConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileImageRequest {

    @NotNull(message = "{profile_image.required}")
    @FileConstraint
    private MultipartFile file;
}
