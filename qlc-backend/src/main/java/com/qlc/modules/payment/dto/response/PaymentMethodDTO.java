package com.qlc.modules.payment.dto.response;

import com.qlc.general.enums.PaymentType;
import com.qlc.general.enums.TransactionType;

public class PaymentMethodDTO {
    private Long id;
    private String nameEn;
    private String nameAr;
    private TransactionType paymentType;

    public TransactionType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(TransactionType paymentType) {
        this.paymentType = paymentType;
    }

    public PaymentMethodDTO(Long id, String nameEn, String nameAr, TransactionType paymentType) {
        this.id = id;
        this.nameEn = nameEn;
        this.nameAr = nameAr;
        this.paymentType = paymentType;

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
