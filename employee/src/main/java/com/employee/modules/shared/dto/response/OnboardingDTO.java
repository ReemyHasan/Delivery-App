package com.employee.modules.shared.dto.response;



public class OnboardingDTO {

    private Long id;

    private String title;

    private String description;
    private int step;
    private String locale;

    public OnboardingDTO() {
    }

    public OnboardingDTO(Long id, String title, String description, int step, String locale) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.step = step;
        this.locale = locale;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStep() {
        return step;
    }

    public void setStep(int step) {
        this.step = step;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }
}
