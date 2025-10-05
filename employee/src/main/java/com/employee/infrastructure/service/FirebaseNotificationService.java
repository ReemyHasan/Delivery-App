package com.employee.infrastructure.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FirebaseNotificationService {

    public void sendNotification(Map<String, String> payload,String title, String message, String fcmToken) {

        try {
            Message msg = Message.builder()
                    .putAllData(payload)
                    .setToken(fcmToken)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(message)
                            .build())
                    .build();

            String response = FirebaseMessaging.getInstance().send(msg);
//            log.info("Firebase notification sent successfully: {}", response);

        } catch (Exception e) {
//            log.error("Failed to send Firebase notification", e);
        }
    }
}