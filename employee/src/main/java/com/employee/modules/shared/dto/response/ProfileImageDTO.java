package com.employee.modules.shared.dto.response;


public class ProfileImageDTO {

    private String profileImagePath;


    public ProfileImageDTO() {

    }

    public ProfileImageDTO(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }

    public void setProfileImagePath(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }
}
