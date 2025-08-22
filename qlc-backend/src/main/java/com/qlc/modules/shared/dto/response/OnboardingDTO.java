package com.qlc.modules.shared.dto.response;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OnboardingDTO {

    private Long id;

    private String title;

    private String description;
    private int step;
    private String locale;
}
