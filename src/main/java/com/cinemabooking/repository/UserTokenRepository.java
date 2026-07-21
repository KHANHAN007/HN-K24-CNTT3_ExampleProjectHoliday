package com.cinemabooking.repository;

import com.cinemabooking.model.UserToken;
import com.cinemabooking.model.UserTokenType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByTokenAndTokenTypeAndUsedAtIsNull(String token, UserTokenType tokenType);

    Optional<UserToken> findTopByUserEmailIgnoreCaseAndTokenTypeAndUsedAtIsNullOrderByCreatedAtDesc(String email, UserTokenType tokenType);
}

