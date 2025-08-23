package com.qlc.infrastructure.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class FirebaseNotificationService {

    public void sendEventNotification(Map<String, Object> payload, String message) {


        // TO DO send Via Firebase SDK
        log.info("Sending Firebase notification: {}", payload);
    }
}