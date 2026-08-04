package com.vldr2212.twofactorauth.dto.iternal;

public record RawCodeWithHash(
        String rawCode,
        String codeHash
) {
}