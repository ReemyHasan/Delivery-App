package com.qlc.modules.payment.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping(RouteConstants.Payment.ACTIVE_PAYMENT_METHODS)
    public ResponseEntity<ApiResponse<List<PaymentMethodDTO>>> getActivePaymentMethods() {
        return ResponseEntity.ok(new ApiResponse<>(true, "", paymentService.getActivePaymentMethods()));
    }

}
