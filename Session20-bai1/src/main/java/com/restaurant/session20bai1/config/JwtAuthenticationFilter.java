package com.restaurant.session20bai1.config;

import com.restaurant.session20bai1.entity.Employee;
import com.restaurant.session20bai1.repository.EmployeeRepository;
import com.restaurant.session20bai1.repository.TokenRepository;
import com.restaurant.session20bai1.security.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader =
                request.getHeader("Authorization");

        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String jwt =
                authHeader.substring(7);

        String username =
                jwtService.extractUsername(jwt);

        Employee employee =
                employeeRepository
                        .findByUsername(username)
                        .orElse(null);

        if (employee != null) {

            boolean tokenValid =
                    tokenRepository.findByToken(jwt)
                            .map(token ->
                                    !token.isExpired()
                                            && !token.isRevoked())
                            .orElse(false);

            if (tokenValid) {

                UserDetails userDetails =
                        org.springframework.security.core.userdetails.User
                                .withUsername(employee.getUsername())
                                .password(employee.getPassword())
                                .authorities(
                                        employee.getRoles()
                                                .stream()
                                                .map(role ->
                                                        new SimpleGrantedAuthority(
                                                                role.getRoleName()
                                                        )
                                                )
                                                .toList()
                                )
                                .build();

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}