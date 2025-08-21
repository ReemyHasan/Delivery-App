package com.tracking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;
import org.springframework.stereotype.Service;

@Service
public class MqttPublisherService {

    @Autowired
    private MessageChannel mqttOutboundChannel;

    public void sendToEmployee(String employeeId, String message) {
        String topic = "logistics/" + employeeId + "/events";
        mqttOutboundChannel.send(MessageBuilder.withPayload(message)
                .setHeader("mqtt_topic", topic)
                .build());
        System.out.println("Sent to " + topic + ": " + message);
    }

    public void sendToClient(String clientId, String message) {
        String topic = "logistics/" + clientId + "/commands";
        mqttOutboundChannel.send(MessageBuilder.withPayload(message)
                .setHeader("mqtt_topic", topic)
                .build());
        System.out.println("Sent to " + topic + ": " + message);
    }
}