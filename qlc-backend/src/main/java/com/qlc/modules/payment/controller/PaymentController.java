package com.qlc.modules.payment.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.dto.request.CreatePackageRequest;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.service.PaymentService;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    @PostMapping(RouteConstants.ClientPackage.PAY)
    public ResponseEntity<ApiResponse<PaymentResult>> payForPackage(
            @AuthenticationPrincipal Client client,
            @PathVariable Long packageId) throws BadRequestException {
        PaymentResult result = paymentService.processPayment(packageId, client);
        return ResponseEntity.ok(new ApiResponse<>(true, "payment_success", result));
    }

    @PostMapping(RouteConstants.EmployeePackage.EMPLOYEE_APPROVE_CASH_PAYMENT)
    public ResponseEntity<ApiResponse<PaymentResult>> approveCashPayment(
            @AuthenticationPrincipal Employee employee,
            @PathVariable Long packageId) throws BadRequestException {
        paymentService.approveCashPayment(packageId, employee);
        return ResponseEntity.ok(new ApiResponse<>(true, "payment_success", null));
    }

}
