package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.exception.AuthenticationFailedException;
import com.vldr2212.twofactorauth.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService - поиск и создание пользователя по идентификатору")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private final String identifier = "user@mail.com";

    @Test
    @DisplayName("findOrCreateUser - возвращает существующего пользователя когда он найден")
    void findOrCreateUser_shouldReturnExisting_whenUserFound() {
        // given
        User existingUser = new User(identifier, IdentifierType.EMAIL);
        when(userRepository.findByAuthIdentifier(identifier)).thenReturn(Optional.of(existingUser));

        // when
        User result = userService.findOrCreateUser(identifier, IdentifierType.EMAIL);

        // then
        assertThat(result).isEqualTo(existingUser);
        verify(userRepository, never()).persist(any(User.class));
    }

    @Test
    @DisplayName("findOrCreateUser - создаёт нового пользователя когда он не найден")
    void findOrCreateUser_shouldCreateNew_whenUserNotFound() {
        // given
        when(userRepository.findByAuthIdentifier(identifier)).thenReturn(Optional.empty());

        // when
        User result = userService.findOrCreateUser(identifier, IdentifierType.EMAIL);

        // then
        assertThat(result.getAuthIdentifier()).isEqualTo(identifier);
        assertThat(result.getIdentifierType()).isEqualTo(IdentifierType.EMAIL);
        verify(userRepository).persist(result);
    }

    @Test
    @DisplayName("findUser - возвращает пользователя когда он найден")
    void findUser_shouldReturnUser_whenFound() {
        // given
        User existingUser = new User(identifier, IdentifierType.EMAIL);
        when(userRepository.findByAuthIdentifier(identifier)).thenReturn(Optional.of(existingUser));

        // when
        User result = userService.findUser(identifier);

        // then
        assertThat(result).isEqualTo(existingUser);
    }

    @Test
    @DisplayName("findUser - бросает ошибку когда пользователь не найден")
    void findUser_shouldThrow_whenNotFound() {
        // given
        when(userRepository.findByAuthIdentifier(identifier)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> userService.findUser(identifier))
                .isInstanceOf(AuthenticationFailedException.class);
    }


}
