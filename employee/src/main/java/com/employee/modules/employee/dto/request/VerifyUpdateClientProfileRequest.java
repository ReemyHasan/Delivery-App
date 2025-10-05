package com.employee.modules.employee.dto.request;

import java.time.LocalDate;

public class VerifyUpdateClientProfileRequest {


    private String full_name;

    private String national_id;

    private String gender;
    private LocalDate birth_date;

    public VerifyUpdateClientProfileRequest(String full_name, String national_id, String gender, LocalDate birth_date) {
        this.full_name = full_name;
        this.national_id = national_id;
        this.gender = gender;
        this.birth_date = birth_date;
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
}
