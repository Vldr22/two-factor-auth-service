package com.vldr2212.twofactorauth.strategy;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.exception.InvalidIdentifierException;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

@Slf4j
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
        log.info("PhoneProcessor.validate input: {}", identifier);
        log.info("Pattern matches: {}", RUSSIAN_PHONE_PATTERN.matcher(identifier).matches());
        if (identifier == null || !RUSSIAN_PHONE_PATTERN.matcher(identifier).matches()) {
            log.error("Invalid phone: {}", identifier);
            throw new InvalidIdentifierException(identifier);
        }
    }
}