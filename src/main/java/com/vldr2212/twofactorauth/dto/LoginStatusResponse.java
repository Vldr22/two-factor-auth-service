package com.vldr2212.twofactorauth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vldr2212.twofactorauth.domain.LoginStatus;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Статус последней попытки входа")
public record LoginStatusResponse(
        @Schema(description = "Статус последней попытки входа")
        LoginStatus loginStatus,

        @Schema(description = "Время  последней попытки входа, null если попыток не было")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime lastAttemptAt
) {
}