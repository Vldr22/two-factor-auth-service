package com.vldr2212.twofactorauth.exception;

import com.vldr2212.twofactorauth.constant.ErrorMessages;
import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.ws.rs.core.Response;

/**
 * Превышено количество попыток ввода кода
 */
public class MaxAttemptsExceededException extends HttpProblem {

    public  MaxAttemptsExceededException() {
        super(builder()
                .withTitle("Max attempts Exceeded")
                .withStatus(Response.Status.TOO_MANY_REQUESTS)
                .withDetail(ErrorMessages.MAX_ATTEMPTS_EXCEEDED)
        );
    }

}