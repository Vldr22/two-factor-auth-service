package com.vldr2212.twofactorauth.strategy;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.exception.InvalidIdentifierException;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;

import java.util.Locale;

/**
 * Обработка email-идентификатора: нормализация в нижний регистр и валидация через аннотация jakarta {@link Email}.
 */
@ApplicationScoped
@RequiredArgsConstructor
public class EmailProcessor implements IdentifierProcessor{

    private final Validator validator;

    @Override
    public IdentifierType getType() {
        return IdentifierType.EMAIL;
    }

    @Override
    public boolean matches(String identifier) {
        return identifier !=null && identifier.contains("@");
    }

    @Override
    public String normalize(String identifier) {
        return identifier.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public void validate(String identifier) {
        if (!validator.validate(new EmailDTO(identifier)).isEmpty()) {
            Log.debugf("Email validation failed: %s", identifier);
            throw new InvalidIdentifierException(identifier);
        }
    }

    private record EmailDTO(
            @Email
            String email
    ) {
    }
}
