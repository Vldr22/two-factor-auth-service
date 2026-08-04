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
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@ApplicationScoped
@RequiredArgsConstructor
public class LoginCodeService {

    private final LoginCodeRepository loginCodeRepository;
    private final UtilsProperties utilsProperties;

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

    public LoginCode findActiveCodeByUser(User user) {
        return loginCodeRepository.findActiveByUser(user)
                .orElseThrow(AuthenticationFailedException::new);
    }

    @Transactional
    public void markLoginCodeAsUse(LoginCode loginCode) {
        loginCode.setStatus(LoginCodeStatus.USED);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void markLoginCodeAsFailed(Long loginCodeId) {
        loginCodeRepository.update(
                "status = ?1 WHERE id = ?2",
                LoginCodeStatus.FAILED,
                loginCodeId
        );
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void incrementAttempts(Long loginCodeId, int currentCount) {
        loginCodeRepository.update(
                "attemptsCallCount = ?1 WHERE id = ?2",
                currentCount + 1,
                loginCodeId
        );
    }

    public LoginCode findLatestByUser(User user) {
        return loginCodeRepository.findLatestByUser(user)
                .orElseThrow(AuthenticationFailedException::new);
    }

    private void invalidatePreviousActiveCode(User user) {
        loginCodeRepository.findActiveByUser(user).ifPresent(
                code -> code.setStatus(LoginCodeStatus.FAILED));
    }

    private RawCodeWithHash generateUniqueCodeForUser(User user) {
        String rawCode = CodeGenerator.generate();
        String codeHash = LoginCodeHasher.hash(rawCode, utilsProperties.secret());

        while (loginCodeRepository.existsByUserAndCodeHash(user, codeHash)) {
            rawCode = CodeGenerator.generate();
            codeHash = LoginCodeHasher.hash(rawCode, utilsProperties.secret());
        }

        return new RawCodeWithHash(rawCode, codeHash);
    }
}