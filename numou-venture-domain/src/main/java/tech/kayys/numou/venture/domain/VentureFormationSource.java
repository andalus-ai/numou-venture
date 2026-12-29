package tech.kayys.numou.venture.domain;

import java.util.Objects;

/**
 * Immutable identity and revision of an external record accepted as the source
 * of a Venture formation. The referenced capability remains authoritative.
 */
public record VentureFormationSource(
        String capability,
        String resourceType,
        String resourceId,
        long sourceRevision
) {
    public VentureFormationSource {
        capability = required(capability, "capability");
        resourceType = required(resourceType, "resourceType");
        resourceId = required(resourceId, "resourceId");
        if (sourceRevision < 1) {
            throw new IllegalArgumentException("sourceRevision must be positive");
        }
    }

    public boolean sameResource(VentureFormationSource other) {
        return other != null
                && capability.equals(other.capability)
                && resourceType.equals(other.resourceType)
                && resourceId.equals(other.resourceId);
    }

    private static String required(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return normalized;
    }
}
