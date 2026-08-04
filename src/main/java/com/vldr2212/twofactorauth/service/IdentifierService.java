package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.exception.InvalidIdentifierException;
import com.vldr2212.twofactorauth.strategy.IdentifierProcessor;
import io.quarkus.arc.All;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApplicationScoped
public class IdentifierService {

    private final Map<IdentifierType, IdentifierProcessor> processors;

    @Inject
    public IdentifierService(@All List<IdentifierProcessor> processors) {
        this.processors = processors.stream()
                .collect(Collectors.toUnmodifiableMap(
                        IdentifierProcessor::getType,
                        Function.identity()
                ));
    }

    public String normalizeAndValidate(String identifier, IdentifierType identifierType) {
        return getProcessor(identifierType).process(identifier);
    }

    public String normalizeAndValidate(String identifier) {
        IdentifierProcessor processor = processors.values().stream()
                .filter(proc -> proc.matches(identifier))
                .findFirst()
                .orElseThrow(() -> new InvalidIdentifierException(identifier));

        return processor.process(identifier);
    }

    private IdentifierProcessor getProcessor(IdentifierType identifierType) {
        IdentifierProcessor processor = processors.get(identifierType);

        if (processor == null) {
            throw new IllegalStateException("No found processor for identifier type: " + identifierType);
        }

        return processor;
    }

}
