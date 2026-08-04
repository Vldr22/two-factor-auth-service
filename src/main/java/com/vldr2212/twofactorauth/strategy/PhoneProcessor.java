package com.vldr2212.twofactorauth.strategy;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.exception.InvalidIdentifierException;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.regex.Pattern;

/**
 * Обработка телефонного идентификатора: приведение к формату +7 для РУ-номеров.
 * Первая 8 также меняется на +7
 */
@ApplicationScoped
public class PhoneProcessor implements IdentifierProcessor{

    private static final Pattern RUSSIAN_PHONE_PATTERN = Pattern.compile("^\\+7\\d{10}$");

    @Override
    public IdentifierType getType() {
        return IdentifierType.PHONE;
    }

    @Override
    public boolean matches(String identifier) {
        return identifier != null
                && !identifier.contains("@")
                && identifier.chars().anyMatch(Character::isDigit);
    }

    @Override
    public String normalize(String identifier) {
        if (identifier == null) {
            throw new InvalidIdentifierException(identifier);
        }

        String digitsOnly = identifier.trim().replaceAll("\\D", "");

        if (digitsOnly.startsWith("8")) {
            digitsOnly = "7" + digitsOnly.substring(1);
        }

        return "+" + digitsOnly;
    }

    @Override
    public void validate(String identifier) {

        if (identifier == null || !RUSSIAN_PHONE_PATTERN.matcher(identifier).matches()) {
            Log.debugf("Invalid phone: %s", identifier);
            throw new InvalidIdentifierException(identifier);
        }
    }
}