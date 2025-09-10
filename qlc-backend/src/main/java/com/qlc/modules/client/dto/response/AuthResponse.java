package com.qlc.modules.client.dto.response;


public class AuthResponse {
    private String token;
    private ClientDTO client;
    private String refreshToken;

    public AuthResponse(String token, ClientDTO client, String refreshToken) {
        this.token = token;
        this.client = client;
        this.refreshToken = refreshToken;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public ClientDTO getClient() {
        return client;
    }

    public void setClient(ClientDTO client) {
        this.client = client;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}