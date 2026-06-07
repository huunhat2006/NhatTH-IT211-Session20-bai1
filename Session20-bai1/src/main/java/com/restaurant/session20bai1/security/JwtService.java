package com.restaurant.session20bai1.security;

import com.restaurant.session20bai1.entity.Employee;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private static final String SECRET_KEY =
            "mySuperSecretKeyForJwtAuthenticationSystem2025";

    private final SecretKey key =
            Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    public String generateAccessToken(Employee employee) {

        List<String> roles =
                employee.getRoles()
                        .stream()
                        .map(role -> role.getRoleName())
                        .toList();

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(employee.getUsername())
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(
                        Date.from(
                                now.plus(15, ChronoUnit.MINUTES)
                        )
                )
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(Employee employee) {

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(employee.getUsername())
                .issuedAt(Date.from(now))
                .expiration(
                        Date.from(
                                now.plus(7, ChronoUnit.DAYS)
                        )
                )
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {

        return extractAllClaims(token)
                .getSubject();
    }

    public boolean isTokenValid(String token, Employee employee) {

        String username = extractUsername(token);

        return username.equals(employee.getUsername());
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}