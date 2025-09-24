package com.qlc.modules.payment.mapper;

import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.model.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodMapper {

    public static PaymentMethodDTO toDto(PaymentMethod method) {
        return new PaymentMethodDTO(
                method.getId(),
                method.getNameEn(),
                method.getNameAr(),
                method.getType()
        );
    }
}
