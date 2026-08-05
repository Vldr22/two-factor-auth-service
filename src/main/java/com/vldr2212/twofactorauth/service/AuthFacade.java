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

/**
 * Оркестратор 3-х сценариев 2-х факторной аутентификации:
 * генерация кода для логина, логин по коду, получение последнего статуса.
 * Собирает шаги из более низкоуровневых сервисов
 */
@ApplicationScoped
@RequiredArgsConstructor
public class AuthFacade {

    private final LoginCodeService loginCodeService;
    private final UserService userService;
    private final LoginCodeValidator loginCodeValidator;
    private final IdentifierService identifierService;

    /**
     * Генерация входа для логина. Нормализует идентификатор -> находит или создает пользователя
     * -> меняет статус предыдущего кода на FAILED при генерации нового
     *
     * @param request идентификатор (email/phone) и тип идентификации
     * @return сгенерированный код и его времени истечения
     */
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

    /**
     * Проверяет переданный код и выполняет попытку входа с учётом срока действия
     * кода и лимита попыток, затем помечает код использованным.
     *
     * @param request идентификатор, его тип и код, полученный при генерации
     * @return сообщение об успешном входе
     */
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

    /**
     * Возвращает статус и время создания последнего кода пользователя.
     *
     * @param identifier email/phone пользователя
     * @return статус последнего кода и время его создания
     */
    @Transactional(Transactional.TxType.SUPPORTS)
    public LoginStatusResponse getStatus(String identifier) {
        User user = userService.findUser(identifier);
        LoginCode loginCode = loginCodeService.findLatestByUser(user);

        Log.infof("Status requested for user: %s", user.getId());
        return new LoginStatusResponse(
                loginCode.getStatus(),
                loginCode.getCreatedAt()
        );
    }

}