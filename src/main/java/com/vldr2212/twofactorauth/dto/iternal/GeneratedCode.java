package com.vldr2212.twofactorauth.dto.iternal;

import com.vldr2212.twofactorauth.domain.LoginCode;

public record GeneratedCode(
        String rawCode,
        LoginCode loginCode
) {
}