package com.qlc.modules.payment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentMethodDTO {
    private Long id;
    private String nameEn;
    private String nameAr;
}
