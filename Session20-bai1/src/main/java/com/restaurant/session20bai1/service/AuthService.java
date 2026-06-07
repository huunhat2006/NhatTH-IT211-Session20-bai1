package com.restaurant.session20bai1.service;

import com.restaurant.session20bai1.dto.*;
import com.restaurant.session20bai1.entity.*;
import com.restaurant.session20bai1.repository.*;
import com.restaurant.session20bai1.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public LoginResponse login(
            LoginRequest request
    ) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee =
                employeeRepository
                        .findByUsername(request.getUsername())
                        .orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(employee);

        String refreshToken =
                jwtService.generateRefreshToken(employee);

        tokenRepository.save(
                Token.builder()
                        .token(accessToken)
                        .tokenType(TokenType.ACCESS)
                        .revoked(false)
                        .expired(false)
                        .employee(employee)
                        .build()
        );

        tokenRepository.save(
                Token.builder()
                        .token(refreshToken)
                        .tokenType(TokenType.REFRESH)
                        .revoked(false)
                        .expired(false)
                        .employee(employee)
                        .build()
        );

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public LoginResponse refreshToken(
            String refreshToken
    ) {

        Token token =
                tokenRepository
                        .findByToken(refreshToken)
                        .orElseThrow();

        if (token.isExpired() || token.isRevoked()) {
            throw new RuntimeException(
                    "Refresh token khong hop le"
            );
        }

        Employee employee =
                token.getEmployee();

        String newAccessToken =
                jwtService.generateAccessToken(employee);

        tokenRepository.save(
                Token.builder()
                        .token(newAccessToken)
                        .tokenType(TokenType.ACCESS)
                        .revoked(false)
                        .expired(false)
                        .employee(employee)
                        .build()
        );

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public void logout(String username) {

        Employee employee =
                employeeRepository
                        .findByUsername(username)
                        .orElseThrow();

        List<Token> tokens =
                tokenRepository
                        .findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(
                                employee.getId()
                        );

        tokens.stream()
                .forEach(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });

        tokenRepository.saveAll(tokens);

        SecurityContextHolder.clearContext();
    }
}