package com.operix.operixbackend.web;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.operix.operixbackend.user.User;
import com.operix.operixbackend.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.operix.operixbackend.user.AuthException;


import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        User user = userService.login(request.getEmail(), request.getPassword());

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName())
                .toList();

        return new LoginResponse(
                user.getId(),
                user.getEmail(),
                roles,
                accessToken,
                refreshToken
        );
    }

    // сюда добавим /refresh ниже 👇
    @PostMapping("/refresh")
    public RefreshResponse refresh(@RequestBody RefreshRequest request) {
        // 1. Проверяем refresh-токен
        DecodedJWT decoded = jwtService.validateRefreshToken(request.getRefreshToken());

        String email = decoded.getSubject();

        // 2. Находим пользователя по email
        User user = userService
                .findByEmail(email)
                .orElseThrow(() -> new AuthException("User not found"));

        // 3. Генерируем НОВЫЕ токены
        String newAccess = jwtService.generateAccessToken(user);
        String newRefresh = jwtService.generateRefreshToken(user);

        return new RefreshResponse(newAccess, newRefresh);
    }

}
