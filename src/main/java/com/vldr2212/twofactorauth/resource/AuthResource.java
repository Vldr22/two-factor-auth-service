package com.vldr2212.twofactorauth.resource;

import com.vldr2212.twofactorauth.dto.*;
import com.vldr2212.twofactorauth.service.AuthFacade;
import com.vldr2212.twofactorauth.service.IdentifierService;
import io.quarkiverse.bucket4j.runtime.RateLimited;
import io.quarkiverse.bucket4j.runtime.resolver.IpResolver;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/api/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
@Tag(name = "Аутентификация", description = "Генерация кода, вход и получение статуса")
public class AuthResource {

    private final AuthFacade authService;
    private final IdentifierService identifierService;

    @POST
    @Path("/code")
    @RateLimited(bucket = "code-generation", identityResolver = IpResolver.class)
    @Operation(
            summary = "Генерация кода для входа",
            description = "Создает новый одноразовый 6й код для указанного email/phone и возвращает его в ответе"
    )
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Код успешно сгенерирован"),
            @APIResponse(responseCode = "400", description = "Некорректный идентификатор")
    })
    public RestResponse<GenerationCodeResponse> generationCode(@Valid GenerationCodeRequest request) {
        GenerationCodeResponse result = authService.generate(request);
        return RestResponse.status(RestResponse.Status.CREATED, result);
    }


    @POST
    @Path("/login")
    @RateLimited(bucket = "login-attempts", identityResolver = IpResolver.class)
    @Operation(
            summary = "Вход по коду",
            description = "Проверяет переданный код и выполняет попытку входа с учётом срока действия и лимита попыток"
    )
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Вход выполнен успешно"),
            @APIResponse(responseCode = "400", description = "Неверный код или идентификатор"),
            @APIResponse(responseCode = "409", description = "Код истёк"),
            @APIResponse(responseCode = "429", description = "Превышено количество попыток")
    })
    public LoginResponse login(@Valid LoginRequest request) {
        return authService.login(request);
    }

    @GET
    @Path("/status")
    @RateLimited(bucket = "status-check", identityResolver = IpResolver.class)
    @Operation(
            summary = "Получение статуса последней попытки входа",
            description = "Возвращает статус последней попытки входа и её время для указанного идентификатора"
    )
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Статус успешно получен"),
            @APIResponse(responseCode = "400", description = "Некорректный идентификатор")
    })
    public LoginStatusResponse getStatus(@QueryParam("identifier") String identifier) {
        String normalized = identifierService.normalizeAndValidate(identifier);
        return authService.getStatus(normalized);
    }

}