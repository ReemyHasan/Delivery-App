package com.qlc.infrastructure.service;


import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SmsService {


    @Async
    public void sendOtp(String phoneNumber, String code) {
        // Your logic to send SMS using external provider
//        String msg = String.valueOf(code);
//        Map<String, String> params = Map.of(
//                "job_name", "sms",
//                "user_name", "your_syriatel_user",
//                "password", "your_syriatel_password",
//                "msg", msg,
//                "sender", "your_syriatel_sender",
//                "to", phoneNumber
//        );
//
//        String url = "https://bms.syriatel.sy/API/SendSMS.aspx?" + buildQueryString(params);
        try {
//            String response = restTemplate.getForObject(url, String.class);
//            System.out.println("SMS sent: " + response);
            System.out.println("SMS sent ");

        } catch (Exception e) {
            System.err.println("SMS failed: " + e.getMessage());
        }
    }

}