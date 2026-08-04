package com.vldr2212.twofactorauth.exception;

import com.vldr2212.twofactorauth.constant.ErrorMessages;
import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.ws.rs.core.Response;

/**
 * Ошибка аутентификации. Скрывает конкретные причины от пользователя
 */
public class AuthenticationFailedException extends HttpProblem {

    public AuthenticationFailedException() {
        super(builder()
                .withTitle("Authentication Failed")
                .withStatus(Response.Status.BAD_REQUEST)
                .withDetail(ErrorMessages.AUTHENTICATION_FAILED)
        );
    }
}
