package com.vldr2212.twofactorauth.exception;

import com.vldr2212.twofactorauth.constant.ErrorMessages;
import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.ws.rs.core.Response;

/**
 * В случае если срок действия кода истек
 */
public class CodeExpiredException extends HttpProblem {

    public CodeExpiredException () {
        super(builder()
                .withTitle("Code expired")
                .withStatus(Response.Status.CONFLICT)
                .withDetail(ErrorMessages.CODE_EXPIRED)
        );
    }

}