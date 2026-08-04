package com.vldr2212.twofactorauth.dto;

import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;

import java.time.LocalDateTime;

public record LoginStatusResponse(
        LoginCodeStatus loginCodeStatus,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime lastAttemptAt
) {
}