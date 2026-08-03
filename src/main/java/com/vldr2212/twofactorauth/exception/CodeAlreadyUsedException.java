package com.vldr2212.twofactorauth.exception;

import com.vldr2212.twofactorauth.constant.ErrorMessages;
import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.ws.rs.core.Response;

public class CodeAlreadyUsedException extends HttpProblem {

    public CodeAlreadyUsedException() {
        super(builder()
                .withTitle("Code already used")
                .withStatus(Response.Status.CONFLICT)
                .withDetail(ErrorMessages.CODE_ALREADY_USED)
        );
    }

}