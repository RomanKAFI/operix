package com.operix.operixbackend.web;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class LoginResponse {

    private Long id;
    private String email;
    private List<String> roles;

    // Новый формат
    private String accessToken;
    private String refreshToken;
}
