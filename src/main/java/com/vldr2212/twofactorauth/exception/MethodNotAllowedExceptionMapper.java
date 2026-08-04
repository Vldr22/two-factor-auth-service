package com.vldr2212.twofactorauth.exception;

import com.vldr2212.twofactorauth.constant.ErrorMessages;
import io.quarkiverse.httpproblem.HttpProblem;
import io.quarkus.logging.Log;
import jakarta.ws.rs.NotAllowedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Обработчик 405 - приводит ответ к единому формату HttpProblem вместо дефолта
 */
@Provider
public class MethodNotAllowedExceptionMapper implements ExceptionMapper<NotAllowedException> {

    @Override
    public Response toResponse(NotAllowedException e) {
        Log.debugf("Method not allowed: %s", e.getMessage());

        return HttpProblem.builder()
                .withTitle("Method Not Allowed")
                .withStatus(Response.Status.METHOD_NOT_ALLOWED)
                .withDetail(ErrorMessages.METHOD_NOT_ALLOWED)
                .build()
                .toResponse();
    }
}