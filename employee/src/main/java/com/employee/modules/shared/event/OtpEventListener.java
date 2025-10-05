package com.employee.modules.shared.event;

import com.employee.modules.shared.event.OtpRequestEvent;
import com.employee.modules.shared.service.OtpService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OtpEventListener {

    private final OtpService otpService;

    public OtpEventListener(OtpService otpService) {
        this.otpService = otpService;
    }

    @Async
    @EventListener
    public void handleOtpRequest(OtpRequestEvent event) {
        String workerThread = Thread.currentThread().getName();

        System.out.println("Working thread (listener): " + workerThread);

        try {
            if (event.getRelatedId() != null && event.getRelatedType() != null) {
                otpService.sendOtp(event.getPhone(), event.getUserId(), event.getUserType(),
                        event.getFingerprint(), event.getOtpType(), event.getRelatedId(), event.getMessage());
            } else {
                otpService.sendOtp(event.getPhone(), event.getUserId(), event.getUserType(), event.getFingerprint(), event.getOtpType(), event.getMessage(), event.isThrowError());

            }


        } catch (Exception ex) {
            System.err.println("Failed to process OTP event: " + ex.getMessage());
        }
    }

}
