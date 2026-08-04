package com.vldr2212.twofactorauth.dto.iternal;

import com.vldr2212.twofactorauth.domain.LoginCode;

/**
 * Внутреннее DTO - результат генерации кода: сырой код (для ответа клиенту)
 * и уже сохранённая сущность {@link LoginCode}.
 */
public record GeneratedCode(
        String rawCode,
        LoginCode loginCode
) {
}