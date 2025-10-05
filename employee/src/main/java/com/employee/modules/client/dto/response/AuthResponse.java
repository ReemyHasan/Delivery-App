package com.employee.modules.client.dto.response;


import com.employee.modules.client.dto.response.ClientDTO;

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

    public ClientDTO getClient() {
        return client;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

}