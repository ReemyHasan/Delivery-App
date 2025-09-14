package com.qlc.modules.payment.dto.response;

public class PaymentMethodDTO {
    private Long id;
    private String nameEn;
    private String nameAr;

    public PaymentMethodDTO(Long id, String nameEn, String nameAr) {
        this.id = id;
        this.nameEn = nameEn;
        this.nameAr = nameAr;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getNameAr() {
        return nameAr;
    }

    public void setNameAr(String nameAr) {
        this.nameAr = nameAr;
    }
}
