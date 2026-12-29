package tech.kayys.numou.venture.domain;

import java.util.Map;
import java.util.Objects;

/** Venture-owned descriptive facts only; no party, financial or operational aggregates. */
public record VentureProfile(
        String name,
        String purpose,
        String scope,
        String description,
        Map<String, String> classifications
) {
    public VentureProfile {
        name = required(name, "name");
        purpose = required(purpose, "purpose");
        scope = required(scope, "scope");
        description = description == null ? "" : description.trim();
        Objects.requireNonNull(classifications, "classifications cannot be null");
        classifications = Map.copyOf(classifications);
        classifications.forEach((key, value) -> {
            required(key, "classification key");
            required(value, "classification value");
        });
    }

    private static String required(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return normalized;
    }
}
