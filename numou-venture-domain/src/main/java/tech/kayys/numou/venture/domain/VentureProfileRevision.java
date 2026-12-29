package tech.kayys.numou.venture.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable audit record for one accepted profile revision. */
public record VentureProfileRevision(
        int version,
        VentureProfile profile,
        UUID actorId,
        String reason,
        Instant recordedAt
) {
    public VentureProfileRevision {
        if (version < 1) throw new IllegalArgumentException("version must be positive");
        Objects.requireNonNull(profile, "profile cannot be null");
        Objects.requireNonNull(actorId, "actorId cannot be null");
        reason = required(reason, "reason");
        Objects.requireNonNull(recordedAt, "recordedAt cannot be null");
    }

    private static String required(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return normalized;
    }
}
