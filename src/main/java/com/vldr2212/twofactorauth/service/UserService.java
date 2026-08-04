package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.User;
import com.vldr2212.twofactorauth.dto.GenerationCodeRequest;
import com.vldr2212.twofactorauth.exception.AuthenticationFailedException;
import com.vldr2212.twofactorauth.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User createUser(GenerationCodeRequest request) {

        User user = new User(
                request.identifier(),
                request.identifierType()
        );

        userRepository.persist(user);
        return user;
    }

    public User findOrCreateUser(GenerationCodeRequest request) {
        return userRepository.findByAuthIdentifier(request.identifier())
                .orElseGet(() -> createUser(request));
    }

    public User findUser(String identifier) {
        return userRepository.findByAuthIdentifier(identifier)
                .orElseThrow(AuthenticationFailedException::new);
    }

}
