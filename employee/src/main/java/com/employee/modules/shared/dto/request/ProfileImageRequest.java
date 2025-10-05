package com.employee.modules.shared.dto.request;

import com.employee.general.utils.validation.FileConstraint;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class ProfileImageRequest {

    @NotNull(message = "{profile_image.required}")
    @FileConstraint
    private MultipartFile file;

    public ProfileImageRequest() {
    }

    public ProfileImageRequest(MultipartFile file) {
        this.file = file;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}
