package com.vldr2212.twofactorauth.resource;

import com.vldr2212.twofactorauth.constant.SuccessMessages;
import com.vldr2212.twofactorauth.dto.*;
import com.vldr2212.twofactorauth.service.AuthService;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.jboss.resteasy.reactive.RestResponse;

import java.time.LocalDateTime;

@Path("/api/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class AuthResource {

    private final AuthService authService;

    @POST
    @Path("/code")
    public RestResponse<GenerationCodeResponse> generationCode(@Valid GenerationCodeRequest request) {
        GenerationCodeResponse result = new GenerationCodeResponse("test", LocalDateTime.now());
        return RestResponse.status(RestResponse.Status.CREATED, result);
    }


    @POST
    @Path("/login")
    public LoginResponse login(@Valid LoginRequest request) {
        return new LoginResponse(SuccessMessages.LOGIN_SUCCESS);
    }

    @GET
    @Path("/status")
    public LoginStatusResponse getStatus(@QueryParam("identifier") String identifier) {
        return null;
    }

}