package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.exception.AuthenticationFailedException;
import com.vldr2212.twofactorauth.repository.UserRepository;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

/**
 * Поиск и создание пользователей по идентификатору (email/phone)
 */
@ApplicationScoped
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User createUser(String identifier, IdentifierType identifierType) {

        User user = new User(
                identifier,
                identifierType
        );

        userRepository.persist(user);
        Log.debugf("User created, id: %s", user.getId());
        return user;
    }

    public User findOrCreateUser(String normalizedIdentifier, IdentifierType identifierType) {
        return userRepository.findByAuthIdentifier(normalizedIdentifier)
                .orElseGet(() -> createUser(normalizedIdentifier, identifierType));
    }

    public User findUser(String identifier) {
        return userRepository.findByAuthIdentifier(identifier)
                .orElseThrow(() -> {
                    Log.debugf("User not found: %s", identifier);
                    return new AuthenticationFailedException();
                });
    }

}
