package com.vldr2212.twofactorauth.repository;

import com.vldr2212.twofactorauth.domain.User;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

    public Optional<User> findByAuthIdentifier(String authIdentifier) {
        return find("authIdentifier = ?1", authIdentifier)
                .firstResultOptional();
    }

}
