package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.dto.iternal.GeneratedCode;
import com.vldr2212.twofactorauth.dto.iternal.RawCodeWithHash;
import com.vldr2212.twofactorauth.exception.AuthenticationFailedException;
import com.vldr2212.twofactorauth.properties.UtilsProperties;
import com.vldr2212.twofactorauth.repository.LoginCodeRepository;
import com.vldr2212.twofactorauth.util.CodeGenerator;
import com.vldr2212.twofactorauth.util.LoginCodeHasher;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

/**
 * Сервис генерации и работы со сгенерированными кодами
 */
@ApplicationScoped
@RequiredArgsConstructor
public class LoginCodeService {

    private final LoginCodeRepository loginCodeRepository;
    private final UtilsProperties utilsProperties;

    /**
     * Инвалидирует предыдущий активный код пользователя и создаёт новый —
     * уникальный относительно всех ранее выданных кодов пользователя.
     */
    @Transactional
    public GeneratedCode createNewCode(User user) {
        invalidatePreviousActiveCode(user);

        RawCodeWithHash rawCodeWithHash = generateUniqueCodeForUser(user);

        LoginCode loginCode = new LoginCode(
                user,
                rawCodeWithHash.codeHash(),
                LocalDateTime.now().plusMinutes(utilsProperties.codeTtlMin())
        );

        loginCodeRepository.persist(loginCode);
        return new GeneratedCode(rawCodeWithHash.rawCode(), loginCode);
    }

    /**
     * Находит активный код пользователя.
     *
     * @throws AuthenticationFailedException если активного кода нет
     */
    public LoginCode findActiveCodeByUser(User user) {
        return loginCodeRepository.findActiveByUser(user)
                .orElseThrow(() -> {
                    Log.debugf("Active code not found for user: %s", user.getId());
                    return new AuthenticationFailedException();
                });
    }

    @Transactional
    public void markLoginCodeAsUse(LoginCode loginCode) {
        loginCode.setStatus(LoginCodeStatus.USED);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void markLoginCodeAsFailed(Long loginCodeId) {
        loginCodeRepository.update(
                "status = ?1, updatedAt = ?2 WHERE id = ?3",
                LoginCodeStatus.FAILED,
                LocalDateTime.now(),
                loginCodeId
        );
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void incrementAttempts(Long loginCodeId, int currentCount) {
        loginCodeRepository.update(
                "attemptsCallCount = ?1, updatedAt = ?2 WHERE id = ?3",
                currentCount + 1,
                LocalDateTime.now(),
                loginCodeId
        );
    }

    /**
     * Находит последний код пользователя (любого статуса).
     *
     * @throws AuthenticationFailedException если пользователь ещё не запрашивал код
     */
    public LoginCode findLatestByUser(User user) {
        return loginCodeRepository.findLatestByUser(user)
                .orElseThrow(() -> {
                    Log.debugf("No codes found for user: %s", user.getId());
                    return new AuthenticationFailedException();
                });
    }

    /**
     * Помечает предыдущий активный код пользователя как {@link LoginCodeStatus#FAILED} —
     * у пользователя в любой момент может быть не более одного активного кода.
     */
    private void invalidatePreviousActiveCode(User user) {
        loginCodeRepository.findActiveByUser(user).ifPresent(
                code -> code.setStatus(LoginCodeStatus.FAILED));
    }

    /**
     * Генерирует код и повторяет попытку при коллизии хеша с ранее выданными
     * пользователю кодами (проверка через {@link LoginCodeRepository#existsByUserAndCodeHash}).
     */
    private RawCodeWithHash generateUniqueCodeForUser(User user) {
        String rawCode = CodeGenerator.generate();
        String codeHash = LoginCodeHasher.hash(rawCode, utilsProperties.secret());

        while (loginCodeRepository.existsByUserAndCodeHash(user, codeHash)) {
            Log.debugf("CodeHash found collision for user: %s", user.getId());
            rawCode = CodeGenerator.generate();
            codeHash = LoginCodeHasher.hash(rawCode, utilsProperties.secret());
        }

        return new RawCodeWithHash(rawCode, codeHash);
    }
}