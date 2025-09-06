package com.qlc.modules.client.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private ClientDTO client;
    private String refreshToken;


}