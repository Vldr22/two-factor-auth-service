package com.vldr2212.twofactorauth.dto.iternal;

/**
 * Внутреннее ДТО содержащие сырой код и хеш кода
 */
public record RawCodeWithHash(
        String rawCode,
        String codeHash
) {
}