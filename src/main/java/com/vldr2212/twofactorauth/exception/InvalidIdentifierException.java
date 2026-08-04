package com.vldr2212.twofactorauth.exception;

import com.vldr2212.twofactorauth.constant.ErrorMessages;
import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.ws.rs.core.Response;

/**
 * Идентификатор не прошел валидацию
 */
public class InvalidIdentifierException extends HttpProblem {

    public InvalidIdentifierException(String identifier) {
        super(builder()
                .withTitle("Invalid identifier")
                .withStatus(Response.Status.BAD_REQUEST)
                .withDetail(ErrorMessages.INCORRECT_IDENTIFIER)
                .with("identifier", identifier)
        );
    }

}