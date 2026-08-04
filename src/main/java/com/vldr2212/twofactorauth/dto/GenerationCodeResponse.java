package com.vldr2212.twofactorauth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Ответ с сгенерированным кодом для логина")
public record GenerationCodeResponse(
        @Schema(description = "Сгенерированный 6-значный код", examples = "432756")
        String code,

        @Schema(description = "Время истечения срока действия кода")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime expiresAt
) {
}
