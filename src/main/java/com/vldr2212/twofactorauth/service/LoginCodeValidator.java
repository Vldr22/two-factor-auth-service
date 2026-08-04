package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.exception.AuthenticationFailedException;
import com.vldr2212.twofactorauth.exception.CodeExpiredException;
import com.vldr2212.twofactorauth.exception.MaxAttemptsExceededException;
import com.vldr2212.twofactorauth.properties.UtilsProperties;
import com.vldr2212.twofactorauth.util.LoginCodeHasher;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@ApplicationScoped
@RequiredArgsConstructor
public class LoginCodeValidator {

    private final UtilsProperties utilsProperties;
    private final LoginCodeService loginCodeService;

    public void validateNonExpired(LoginCode loginCode) {
        if (LocalDateTime.now().isAfter(loginCode.getExpiresAt())) {
            loginCodeService.markLoginCodeAsFailed(loginCode.getId());
            Log.debugf("Code expired for loginCodeId %d", loginCode.getId());
            throw new CodeExpiredException();
        }
    }

    public void validateAttempts(LoginCode loginCode) {
        if (loginCode.getAttemptsCallCount() >= utilsProperties.maxAttempts()) {
            loginCodeService.markLoginCodeAsFailed(loginCode.getId());
            Log.warnf("Max attempts for loginCodeId %d", loginCode.getId());
            throw new MaxAttemptsExceededException();
        }
    }

    public void validateCodeValue(LoginCode loginCode, String inputCode) {
        String inputCodeHash = LoginCodeHasher.hash(inputCode, utilsProperties.secret());

        if (!inputCodeHash.equals(loginCode.getCodeHash())) {
            loginCodeService.incrementAttempts(
                    loginCode.getId(),
                    loginCode.getAttemptsCallCount()
            );
            Log.debugf("Invalid code attempt for loginCodeId %d", loginCode.getId());
            throw new AuthenticationFailedException();
        }
    }

}