package com.vldr2212.twofactorauth.dto;

import com.vldr2212.twofactorauth.domain.LoginCodeStatus;

import java.time.LocalDateTime;

public record LoginStatusResponse(
        LoginCodeStatus loginCodeStatus,
        LocalDateTime lastAttemptAt
) {
}