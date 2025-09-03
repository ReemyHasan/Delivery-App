package com.qlc.modules.client.event;

import com.qlc.modules.client.model.Client;
import org.springframework.context.ApplicationEvent;

public class ClientRegisteredEvent extends ApplicationEvent {
    private final Client client;

    public ClientRegisteredEvent(Object source, Client client) {
        super(source);
        this.client = client;
    }

    public Client getClient() {
        return client;
    }
}
