package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.constant.SuccessMessages;
import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.dto.*;
import com.vldr2212.twofactorauth.dto.iternal.GeneratedCode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@ApplicationScoped
@RequiredArgsConstructor
public class AuthFacade {

    private final LoginCodeService loginCodeService;
    private final UserService userService;
    private final LoginCodeValidator loginCodeValidator;

    @Transactional
    public GenerationCodeResponse generate(GenerationCodeRequest request) {
        User user = userService.findOrCreateUser(request);
        GeneratedCode generatedCode = loginCodeService.createNewCode(user);

        return new GenerationCodeResponse(
                generatedCode.rawCode(),
                generatedCode.loginCode().getExpiresAt()
        );
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userService.findUser(request.identifier());
        LoginCode loginCode = loginCodeService.findActiveCodeByUser(user);

        loginCodeValidator.validateNonExpired(loginCode);
        loginCodeValidator.validateAttempts(loginCode);
        loginCodeValidator.validateCodeValue(loginCode, request.code());

        loginCodeService.markLoginCodeAsUse(loginCode);

        return new LoginResponse(SuccessMessages.LOGIN_SUCCESS);
    }

    @Transactional
    public LoginStatusResponse getStatus(String identifier) {
        User user = userService.findUser(identifier);
        LoginCode loginCode = loginCodeService.findLatestByUser(user);

        return new LoginStatusResponse(
                loginCode.getStatus(),
                loginCode.getCreatedAt()
        );
    }

}