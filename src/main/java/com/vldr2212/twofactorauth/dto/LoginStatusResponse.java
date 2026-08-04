package com.vldr2212.twofactorauth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Статус последней попытки входа")
public record LoginStatusResponse(
        @Schema(description = "Статус последнего кода")
        LoginCodeStatus loginCodeStatus,

        @Schema(description = "Время создания последнего запрошенного кода")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime lastAttemptAt
) {
}