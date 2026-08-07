package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;
import com.vldr2212.twofactorauth.domain.LoginStatus;
import com.vldr2212.twofactorauth.dto.LoginStatusResponse;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;

/**
 * Выводит статус последней попытки входа из состояния кода
 * Вычисление статуса совершает сервисный слой, статус входа не хранится в БД
 */
@ApplicationScoped
public class LoginStatusMapper {

    public LoginStatusResponse toStatusResponse(LoginCode loginCode) {
        if (loginCode.getStatus() == LoginCodeStatus.USED) {
            return new LoginStatusResponse(LoginStatus.SUCCESS, loginCode.getUpdatedAt());
        }

        if (loginCode.getStatus() == LoginCodeStatus.FAILED) {
            return new LoginStatusResponse(LoginStatus.FAILED, loginCode.getUpdatedAt());
        }

        boolean isExpired = LocalDateTime.now().isAfter(loginCode.getExpiresAt());
        if (isExpired) {
            return new LoginStatusResponse(LoginStatus.FAILED, null);
        }

        return new LoginStatusResponse(LoginStatus.NO_ATTEMPTS, null);
    }


}
