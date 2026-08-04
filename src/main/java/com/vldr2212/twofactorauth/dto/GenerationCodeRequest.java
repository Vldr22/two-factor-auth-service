package com.vldr2212.twofactorauth.dto;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Запрос на генерацию кода для логина")
public record GenerationCodeRequest(
        @Schema(description = "Идентификатор для входа: email/phone", examples = "user@mail.com")
        @NotBlank
        String identifier,

        @Schema(description = "Схема идентификатора")
        @NotNull
        IdentifierType identifierType
) {
}