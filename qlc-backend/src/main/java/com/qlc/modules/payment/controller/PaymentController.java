package com.qlc.modules.payment.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.service.PaymentService;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping(RouteConstants.Payment.PAY)
    public ResponseEntity<ApiResponse<PaymentResult>> payForPackage(@PathVariable Long packageId,
                                                                    @AuthenticationPrincipal Client client){
        PaymentResult result = paymentService.processPayment(packageId);
        return ResponseEntity.ok(new ApiResponse<>(true, "payment_success", result));
    }

}
