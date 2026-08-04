package com.vldr2212.twofactorauth.repository;

import com.vldr2212.twofactorauth.domain.LoginCode;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;
import com.vldr2212.twofactorauth.domain.User;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class LoginCodeRepository implements PanacheRepository<LoginCode> {

    public Optional<LoginCode> findActiveByUser(User user) {
        return find("user = ?1 AND status = ?2", user, LoginCodeStatus.ACTIVE)
                .firstResultOptional();
    }

    public Optional<LoginCode> findLatestByUser(User user) {
        return find("user = ?1 ORDER BY createdAt DESC", user)
                .firstResultOptional();
    }

    public boolean existsByUserAndCodeHash(User user, String codeHash) {
        return count("user = ?1AND codeHash = ?2", user, codeHash) > 0;
    }

}
