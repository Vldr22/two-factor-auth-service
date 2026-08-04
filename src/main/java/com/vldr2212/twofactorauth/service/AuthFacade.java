package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.constant.SuccessMessages;
import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.dto.*;
import com.vldr2212.twofactorauth.dto.iternal.GeneratedCode;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@ApplicationScoped
@RequiredArgsConstructor
public class AuthFacade {

    private final LoginCodeService loginCodeService;
    private final UserService userService;
    private final LoginCodeValidator loginCodeValidator;
    private final IdentifierService identifierService;

    @Transactional
    public GenerationCodeResponse generate(GenerationCodeRequest request) {
        String normalizedIdentifier = identifierService.normalizeAndValidate(
                request.identifier(),
                request.identifierType()
        );

        User user = userService.findOrCreateUser(normalizedIdentifier, request.identifierType());
        GeneratedCode generatedCode = loginCodeService.createNewCode(user);

        Log.infof("Generated code for user: %s", user.getId());
        return new GenerationCodeResponse(
                generatedCode.rawCode(),
                generatedCode.loginCode().getExpiresAt()
        );
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String normalized = identifierService.normalizeAndValidate(
                request.identifier(),
                request.identifierType()

        );

        User user = userService.findUser(normalized);

        LoginCode loginCode = loginCodeService.findActiveCodeByUser(user);

        loginCodeValidator.validateNonExpired(loginCode);
        loginCodeValidator.validateAttempts(loginCode);
        loginCodeValidator.validateCodeValue(loginCode, request.code());

        loginCodeService.markLoginCodeAsUse(loginCode);

        Log.infof("Success login for user: %s", user.getId());
        return new LoginResponse(SuccessMessages.LOGIN_SUCCESS);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public LoginStatusResponse getStatus(String identifier) {
        User user = userService.findUser(identifier);
        LoginCode loginCode = loginCodeService.findLatestByUser(user);

        return new LoginStatusResponse(
                loginCode.getStatus(),
                loginCode.getCreatedAt()
        );
    }

}