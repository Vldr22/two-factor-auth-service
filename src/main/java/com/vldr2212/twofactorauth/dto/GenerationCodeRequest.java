package com.vldr2212.twofactorauth.dto;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GenerationCodeRequest(
        @NotBlank
        String identifier,

        @NotNull
        IdentifierType identifierType
) {
}