package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.exception.AuthenticationFailedException;
import com.vldr2212.twofactorauth.exception.CodeExpiredException;
import com.vldr2212.twofactorauth.exception.MaxAttemptsExceededException;
import com.vldr2212.twofactorauth.properties.UtilsProperties;
import com.vldr2212.twofactorauth.util.LoginCodeHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginCodeValidatorTest - проверка срока действия, лимитов на ввод кода и валидации значения")
public class LoginCodeValidatorTest {

    @Mock
    private UtilsProperties utilsProperties;

    @Mock
    private LoginCodeService loginCodeService;

    @InjectMocks
    private LoginCodeValidator loginCodeValidator;

    private LoginCode loginCode;

    @BeforeEach
    void setUp() {
        loginCode = new LoginCode();
        loginCode.setId(1L);
        loginCode.setAttemptsCallCount(0);
    }


    @Test
    @DisplayName("validateNoNExpired - не бросает ошибку если срок кода еще не истек")
    void validateNonExpired_shouldPass_whenCodeNonExpired() {
        // given
        loginCode.setExpiresAt(LocalDateTime.now().plusMinutes(1));

        //when
        assertThatCode(() -> loginCodeValidator.validateNonExpired(loginCode))
                .doesNotThrowAnyException();

        //then
        verify(loginCodeService, never()).markLoginCodeAsFailed(any());
    }

    @Test
    @DisplayName("validateNoNExpired - бросает ошибку и отмечает код FAILED если срок действия кода истек")
    void validateNonExpired_shouldThrowAndMarkFailed_whenCodeExpired() {
        // given
        loginCode.setExpiresAt(LocalDateTime.now().minusMinutes(1));

        //when
        assertThatThrownBy(() -> loginCodeValidator.validateNonExpired(loginCode))
                .isInstanceOf(CodeExpiredException.class);

        //then
        verify(loginCodeService).markLoginCodeAsFailed(loginCode.getId());
    }

    @Test
    @DisplayName("validateAttempts - бросает ошибку и помечает код проваленным при превышении лимита попыток")
    void validateAttempts_shouldThrowAndMarkFailed_whenMaxAttemptsExceeded() {
        // given
        loginCode.setAttemptsCallCount(3);
        when(utilsProperties.maxAttempts()).thenReturn(3);

        // when
        assertThatThrownBy(() -> loginCodeValidator.validateAttempts(loginCode))
                .isInstanceOf(MaxAttemptsExceededException.class);

        // then
        verify(loginCodeService).markLoginCodeAsFailed(loginCode.getId());
    }

    @Test
    @DisplayName("validateAttempts - не бросает ошибку когда лимит попыток не превышен")
    void validateAttempts_shouldPass_whenAttemptsWithinLimit() {
        // given
        loginCode.setAttemptsCallCount(1);
        when(utilsProperties.maxAttempts()).thenReturn(3);

        // when
        assertThatCode(() -> loginCodeValidator.validateAttempts(loginCode))
                .doesNotThrowAnyException();

        // then
        verify(loginCodeService, never()).markLoginCodeAsFailed(any());
    }

    @Test
    @DisplayName("validateCodeValue - бросает ошибку и увеличивает счётчик попыток когда код неверный")
    void validateCodeValue_shouldThrowAndIncrementAttempts_whenCodeInvalid() {
        // given
        loginCode.setCodeHash("correct-code-hash");
        when(utilsProperties.secret()).thenReturn("test-secret-value");

        // when
        assertThatThrownBy(() -> loginCodeValidator.validateCodeValue(loginCode, "123456"))
                .isInstanceOf(AuthenticationFailedException.class);

        // then
        verify(loginCodeService).incrementAttempts(loginCode.getId(), loginCode.getAttemptsCallCount());
    }

    @Test
    @DisplayName("validateCodeValue - не бросает ошибку когда хеш совпадает")
    void validateCodeValue_shouldPass_whenHashMatches() {
        // given
        when(utilsProperties.secret()).thenReturn("test-secret");
        String correctHash = LoginCodeHasher.hash("123456", "test-secret");
        loginCode.setCodeHash(correctHash);

        // when
        assertThatCode(() -> loginCodeValidator.validateCodeValue(loginCode, "123456"))
                .doesNotThrowAnyException();

        // then
        verify(loginCodeService, never()).incrementAttempts(any(), anyInt());
    }

}
