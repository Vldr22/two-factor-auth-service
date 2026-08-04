package com.vldr2212.twofactorauth.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record LoginResponse(
        @Schema(description = "Сообщение об успешном входе", examples = "Вход успешно выполнен")
        String message
) {
}
