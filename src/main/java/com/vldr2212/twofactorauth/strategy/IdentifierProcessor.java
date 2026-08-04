package com.vldr2212.twofactorauth.strategy;

import com.vldr2212.twofactorauth.domain.IdentifierType;

/**
 * Стратегия обработки идентификатора (email/phone): определение типа, нормализация и валидация.
 * Реализация должна иметь непересекающиеся зоны, иначе {@link #matches(String)} автоопределение не будет работать
 */
public interface IdentifierProcessor {

    IdentifierType getType();

    boolean matches(String identifier);

    String normalize(String identifier);

    void validate(String identifier);

    default String process(String identifier) {
        String normalizedIdentifier = normalize(identifier);
        validate(normalizedIdentifier);
        return  normalizedIdentifier;
    }
}