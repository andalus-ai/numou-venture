package tech.kayys.numou.venture.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable, actor-attributed record of an accepted lifecycle transition. */
public record LifecycleDecision(
        long aggregateRevision,
        VentureStatus from,
        VentureStatus to,
        UUID actorId,
        String reason,
        String policyVersion,
        Instant decidedAt
) {
    public LifecycleDecision {
        if (aggregateRevision < 1) throw new IllegalArgumentException("aggregateRevision must be positive");
        Objects.requireNonNull(from, "from cannot be null");
        Objects.requireNonNull(to, "to cannot be null");
        Objects.requireNonNull(actorId, "actorId cannot be null");
        reason = required(reason, "reason");
        policyVersion = required(policyVersion, "policyVersion");
        Objects.requireNonNull(decidedAt, "decidedAt cannot be null");
        if (from == to) throw new IllegalArgumentException("lifecycle transition must change state");
    }

    private static String required(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return normalized;
    }
}
