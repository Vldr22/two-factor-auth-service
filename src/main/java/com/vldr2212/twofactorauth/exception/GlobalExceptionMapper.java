package com.vldr2212.twofactorauth.exception;

import com.vldr2212.twofactorauth.constant.ErrorMessages;
import io.quarkiverse.httpproblem.HttpProblem;
import io.quarkus.logging.Log;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Обработчик для непредвиденных исключений - 500 без утечки данных клиенту, стектрейс пишем в лог
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable e) {
        Log.error("Unhandled exception: ", e);
        return HttpProblem.builder()
                .withTitle("Internal Server Error")
                .withStatus(Response.Status.INTERNAL_SERVER_ERROR)
                .withDetail(ErrorMessages.UNEXPECTED_SERVER)
                .build()
                .toResponse();
    }
}
