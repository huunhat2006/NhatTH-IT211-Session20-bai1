package com.restaurant.session20bai1.repository;

import com.restaurant.session20bai1.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByToken(String token);

    List<Token> findAllByEmployeeId(Long employeeId);

    List<Token> findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(
            Long employeeId
    );
}