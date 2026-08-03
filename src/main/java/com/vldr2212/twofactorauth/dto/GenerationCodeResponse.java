package com.vldr2212.twofactorauth.dto;

import java.time.LocalDateTime;

public record GenerationCodeResponse(
        String code,
        LocalDateTime expiresAt
) {
}
