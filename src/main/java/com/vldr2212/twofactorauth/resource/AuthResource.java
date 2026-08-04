package com.vldr2212.twofactorauth.resource;

import com.vldr2212.twofactorauth.dto.*;
import com.vldr2212.twofactorauth.service.AuthFacade;
import com.vldr2212.twofactorauth.service.IdentifierService;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/api/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class AuthResource {

    private final AuthFacade authService;
    private final IdentifierService identifierService;

    @POST
    @Path("/code")
    public RestResponse<GenerationCodeResponse> generationCode(@Valid GenerationCodeRequest request) {
        GenerationCodeResponse result = authService.generate(request);
        return RestResponse.status(RestResponse.Status.CREATED, result);
    }

    @POST
    @Path("/login")
    public LoginResponse login(@Valid LoginRequest request) {
        return authService.login(request);
    }

    @GET
    @Path("/status")
    public LoginStatusResponse getStatus(@QueryParam("identifier") String identifier) {
        String normalized = identifierService.normalizeAndValidate(identifier);
        return authService.getStatus(normalized);
    }

}