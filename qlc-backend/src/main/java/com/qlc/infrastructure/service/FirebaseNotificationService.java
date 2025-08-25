package com.qlc.infrastructure.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

@Slf4j
@Service
public class FirebaseNotificationService {

    public void sendEventNotification(Map<String, String> payload,String title, String message, String fcmToken) {

        try {
            Message msg = Message.builder()
                    .putAllData(payload)
                    .setToken(fcmToken) // device FCM token
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(message)
                            .build())
                    .build();

            String response = FirebaseMessaging.getInstance().send(msg);
            log.info("Firebase notification sent successfully: {}", response);

        } catch (Exception e) {
            log.error("Failed to send Firebase notification", e);
        }
    }
}