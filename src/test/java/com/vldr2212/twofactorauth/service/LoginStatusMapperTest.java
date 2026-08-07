package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;
import com.vldr2212.twofactorauth.domain.LoginStatus;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.dto.LoginStatusResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LoginStatusMapper - вывод статуса последней попытки входа из состояния кода")
class LoginStatusMapperTest {

    private final LoginStatusMapper mapper = new LoginStatusMapper();

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("user@mail.com", IdentifierType.EMAIL);
    }

    @Test
    @DisplayName("USED код -> SUCCESS")
    void toStatusResponse_shouldReturnSuccess_whenCodeUsed() {
        LoginCode code = new LoginCode(user, "hash", LocalDateTime.now().plusMinutes(5));
        code.setStatus(LoginCodeStatus.USED);

        LoginStatusResponse result = mapper.toStatusResponse(code);

        assertThat(result.loginStatus()).isEqualTo(LoginStatus.SUCCESS);
    }

    @Test
    @DisplayName("FAILED код -> FAILED")
    void toStatusResponse_shouldReturnFailed_whenCodeFailed() {
        LoginCode code = new LoginCode(user, "hash", LocalDateTime.now().plusMinutes(5));
        code.setStatus(LoginCodeStatus.FAILED);

        LoginStatusResponse result = mapper.toStatusResponse(code);

        assertThat(result.loginStatus()).isEqualTo(LoginStatus.FAILED);
    }

    @Test
    @DisplayName("FAILED код после реальной попытки -> время из updatedAt")
    void toStatusResponse_shouldReturnFailedWithTime_whenCodeFailed() {
        LoginCode code = new LoginCode(user, "hash", LocalDateTime.now().plusMinutes(5));
        code.setStatus(LoginCodeStatus.FAILED);
        code.setUpdatedAt(LocalDateTime.now());

        LoginStatusResponse result = mapper.toStatusResponse(code);

        assertThat(result.loginStatus()).isEqualTo(LoginStatus.FAILED);
        assertThat(result.lastAttemptAt()).isNotNull();
    }

    @Test
    @DisplayName("истёкший ACTIVE код -> FAILED")
    void toStatusResponse_shouldReturnFailed_whenCodeExpired() {
        LoginCode code = new LoginCode(user, "hash", LocalDateTime.now().minusMinutes(1));

        LoginStatusResponse result = mapper.toStatusResponse(code);

        assertThat(result.loginStatus()).isEqualTo(LoginStatus.FAILED);
        assertThat(result.lastAttemptAt()).isNull();
    }

    @Test
    @DisplayName("ACTIVE неистёкший код без попыток -> NO_ATTEMPTS и время null")
    void toStatusResponse_shouldReturnNoAttempts_whenActiveAndNotExpired() {
        LoginCode code = new LoginCode(user, "hash", LocalDateTime.now().plusMinutes(5));

        LoginStatusResponse result = mapper.toStatusResponse(code);

        assertThat(result.loginStatus()).isEqualTo(LoginStatus.NO_ATTEMPTS);
        assertThat(result.lastAttemptAt()).isNull();
    }
}