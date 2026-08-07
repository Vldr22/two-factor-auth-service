package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.dto.iternal.GeneratedCode;
import com.vldr2212.twofactorauth.exception.AuthenticationFailedException;
import com.vldr2212.twofactorauth.properties.UtilsProperties;
import com.vldr2212.twofactorauth.repository.LoginCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginCodeService - генерация, поиск и изменение статуса кода входа")
class LoginCodeServiceTest {

    @Mock
    private LoginCodeRepository loginCodeRepository;

    @Mock
    private UtilsProperties utilsProperties;

    @InjectMocks
    private LoginCodeService loginCodeService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("user@mail.com", IdentifierType.EMAIL);
    }

    @Test
    @DisplayName("createNewCode - перегенерирует код при коллизии хеша")
    void createNewCode_shouldRetryGeneration_whenHashCollision() {
        // given
        when(utilsProperties.secret()).thenReturn("test-secret");
        when(utilsProperties.codeTtlMin()).thenReturn(5);
        when(loginCodeRepository.findActiveByUser(user)).thenReturn(Optional.empty());
        when(loginCodeRepository.existsByUserAndCodeHash(eq(user), any()))
                .thenReturn(true)
                .thenReturn(false);

        // when
        GeneratedCode result = loginCodeService.createNewCode(user);

        // then
        assertThat(result.rawCode()).hasSize(6);
        verify(loginCodeRepository, times(2)).existsByUserAndCodeHash(eq(user), any());
        verify(loginCodeRepository, times(1)).persist(any(LoginCode.class));
    }

    @Test
    @DisplayName("createNewCode - сохраняет код сразу когда коллизий нет")
    void createNewCode_shouldPersistImmediately_whenNoCollision() {
        // given
        when(utilsProperties.secret()).thenReturn("test-secret");
        when(utilsProperties.codeTtlMin()).thenReturn(5);
        when(loginCodeRepository.findActiveByUser(user)).thenReturn(Optional.empty());
        when(loginCodeRepository.existsByUserAndCodeHash(eq(user), any())).thenReturn(false);

        // when
        loginCodeService.createNewCode(user);

        // then
        verify(loginCodeRepository, times(1)).existsByUserAndCodeHash(eq(user), any());
        verify(loginCodeRepository, times(1)).persist(any(LoginCode.class));
    }

    @Test
    @DisplayName("createNewCode - помечает предыдущий активный код проваленным")
    void createNewCode_shouldInvalidatePreviousActiveCode() {
        // given
        LoginCode previousCode = new LoginCode(user, "old-hash", null);
        previousCode.setStatus(LoginCodeStatus.ACTIVE);

        when(utilsProperties.secret()).thenReturn("test-secret");
        when(utilsProperties.codeTtlMin()).thenReturn(5);
        when(loginCodeRepository.findActiveByUser(user)).thenReturn(Optional.of(previousCode));
        when(loginCodeRepository.existsByUserAndCodeHash(eq(user), any())).thenReturn(false);

        // when
        loginCodeService.createNewCode(user);

        // then
        assertThat(previousCode.getStatus()).isEqualTo(LoginCodeStatus.FAILED);
    }

    @Test
    @DisplayName("findActiveCodeByUser - возвращает активный код когда он найден")
    void findActiveCodeByUser_shouldReturnCode_whenFound() {
        // given
        LoginCode activeCode = new LoginCode(user, "hash", null);
        when(loginCodeRepository.findActiveByUser(user)).thenReturn(Optional.of(activeCode));

        // when
        LoginCode result = loginCodeService.findActiveCodeByUser(user);

        // then
        assertThat(result).isEqualTo(activeCode);
    }

    @Test
    @DisplayName("findActiveCodeByUser - бросает ошибку когда активный код не найден")
    void findActiveCodeByUser_shouldThrow_whenNotFound() {
        // given
        when(loginCodeRepository.findActiveByUser(user)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> loginCodeService.findActiveCodeByUser(user))
                .isInstanceOf(AuthenticationFailedException.class);
    }

    @Test
    @DisplayName("markLoginCodeAsUse - выставляет статус USED")
    void markLoginCodeAsUse_shouldSetUsedStatus() {
        // given
        LoginCode loginCode = new LoginCode(user, "hash", null);

        // when
        loginCodeService.markLoginCodeAsUse(loginCode);

        // then
        assertThat(loginCode.getStatus()).isEqualTo(LoginCodeStatus.USED);
    }

    @Test
    @DisplayName("markLoginCodeAsFailed - вызывает обновление статуса на FAILED")
    void markLoginCodeAsFailed_shouldCallUpdate() {
        // when
        loginCodeService.markLoginCodeAsFailed(1L);

        // then
        verify(loginCodeRepository).update(
                eq("status = ?1, updatedAt = ?2 WHERE id = ?3"),
                eq(LoginCodeStatus.FAILED),
                any(LocalDateTime.class),
                eq(1L)
        );
    }

    @Test
    @DisplayName("incrementAttempts - вызывает обновление счётчика попыток")
    void incrementAttempts_shouldCallUpdate() {
        // when
        loginCodeService.incrementAttempts(1L, 2);

        // then
        verify(loginCodeRepository).update(
                eq("attemptsCallCount = ?1, updatedAt = ?2 WHERE id = ?3"),
                eq(3),
                any(LocalDateTime.class),
                eq(1L)
        );
    }

    @Test
    @DisplayName("findLatestByUser - возвращает последний код когда он найден")
    void findLatestByUser_shouldReturnCode_whenFound() {
        // given
        LoginCode latestCode = new LoginCode(user, "hash", null);
        when(loginCodeRepository.findLatestByUser(user)).thenReturn(Optional.of(latestCode));

        // when
        LoginCode result = loginCodeService.findLatestByUser(user);

        // then
        assertThat(result).isEqualTo(latestCode);
    }

    @Test
    @DisplayName("findLatestByUser - бросает ошибку когда код не найден")
    void findLatestByUser_shouldThrow_whenNotFound() {
        // given
        when(loginCodeRepository.findLatestByUser(user)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> loginCodeService.findLatestByUser(user))
                .isInstanceOf(AuthenticationFailedException.class);
    }
}
