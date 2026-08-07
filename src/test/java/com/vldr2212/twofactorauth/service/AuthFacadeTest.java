package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.*;
import com.vldr2212.twofactorauth.dto.*;
import com.vldr2212.twofactorauth.dto.iternal.GeneratedCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthFacade - оркестрация генерации кода, входа и получения статуса")
class AuthFacadeTest {

    @Mock
    private LoginCodeService loginCodeService;

    @Mock
    private UserService userService;

    @Mock
    private LoginCodeValidator loginCodeValidator;

    @Mock
    private IdentifierService identifierService;

    @Mock
    private LoginStatusMapper loginStatusMapper;

    @InjectMocks
    private AuthFacade authFacade;

    private User user;
    private LoginCode loginCode;

    @BeforeEach
    void setUp() {
        user = new User("user@mail.com", IdentifierType.EMAIL);
        loginCode = new LoginCode(user, "hash", LocalDateTime.now().plusMinutes(5));
        loginCode.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("generate - возвращает код и время истечения")
    void generate_shouldReturnCodeAndExpiration() {
        // given
        GenerationCodeRequest request = new GenerationCodeRequest("user@mail.com", IdentifierType.EMAIL);
        GeneratedCode generatedCode = new GeneratedCode("123456", loginCode);

        when(identifierService.normalizeAndValidate("user@mail.com", IdentifierType.EMAIL))
                .thenReturn("user@mail.com");
        when(userService.findOrCreateUser("user@mail.com", IdentifierType.EMAIL)).thenReturn(user);
        when(loginCodeService.createNewCode(user)).thenReturn(generatedCode);

        // when
        GenerationCodeResponse result = authFacade.generate(request);

        // then
        assertThat(result.code()).isEqualTo("123456");
        assertThat(result.expiresAt()).isEqualTo(loginCode.getExpiresAt());
    }

    @Test
    @DisplayName("login - выполняет успешный вход при корректном коде")
    void login_shouldSucceed_whenCodeValid() {
        // given
        LoginRequest request = new LoginRequest("user@mail.com", IdentifierType.EMAIL, "123456");

        when(identifierService.normalizeAndValidate("user@mail.com", IdentifierType.EMAIL))
                .thenReturn("user@mail.com");
        when(userService.findUser("user@mail.com")).thenReturn(user);
        when(loginCodeService.findActiveCodeByUser(user)).thenReturn(loginCode);

        // when
        LoginResponse result = authFacade.login(request);

        // then
        assertThat(result.message()).isNotBlank();
        verify(loginCodeValidator).validateNonExpired(loginCode);
        verify(loginCodeValidator).validateAttempts(loginCode);
        verify(loginCodeValidator).validateCodeValue(loginCode, "123456");
        verify(loginCodeService).markLoginCodeAsUse(loginCode);
    }

    @Test
    @DisplayName("getStatus - отдает  построение ответа мапперу")
    void getStatus_shouldDelegateToMapper() {
        // given
        String identifier = "user@mail.com";
        LoginStatusResponse expected = new LoginStatusResponse(LoginStatus.SUCCESS, loginCode.getUpdatedAt());

        when(userService.findUser(identifier)).thenReturn(user);
        when(loginCodeService.findLatestByUser(user)).thenReturn(loginCode);
        when(loginStatusMapper.toStatusResponse(loginCode)).thenReturn(expected);

        // when
        LoginStatusResponse result = authFacade.getStatus(identifier);

        // then
        assertThat(result.loginStatus()).isEqualTo(LoginStatus.SUCCESS);
        verify(userService).findUser(identifier);
        verify(loginCodeService).findLatestByUser(user);
        verify(loginStatusMapper).toStatusResponse(loginCode);
    }
}