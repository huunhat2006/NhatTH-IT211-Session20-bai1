package com.restaurant.session20bai1.controller;

import com.restaurant.session20bai1.dto.*;
import com.restaurant.session20bai1.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(
            @RequestBody RefreshTokenRequest request
    ) {
        return authService.refreshToken(
                request.getRefreshToken()
        );
    }

    @PostMapping("/logout")
    public MessageResponse logout(
            Authentication authentication
    ) {

        authService.logout(
                authentication.getName()
        );

        return new MessageResponse(
                "Dang xuat thanh cong"
        );
    }
}