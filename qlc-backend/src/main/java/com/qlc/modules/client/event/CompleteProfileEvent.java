package com.qlc.modules.client.event;

import com.qlc.modules.client.model.Client;
import org.springframework.context.ApplicationEvent;

public class CompleteProfileEvent extends ApplicationEvent {

    private final String fcmToken;
    private final Client client;



    public CompleteProfileEvent(Object source, Client client, String fcmToken) {
        super(source);
        this.fcmToken = fcmToken;
        this.client = client;


    }

    public String getFcmToken() {
        return fcmToken;
    }
    public Client getClient() {
        return client;
    }

}