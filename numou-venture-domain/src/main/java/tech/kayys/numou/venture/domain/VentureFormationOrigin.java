package tech.kayys.numou.venture.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Provenance of the external decision that caused this Venture to be registered. */
public record VentureFormationOrigin(
        VentureFormationSource source,
        UUID acceptedBy,
        String reason,
        Instant acceptedAt
) {
    public VentureFormationOrigin {
        Objects.requireNonNull(source, "source cannot be null");
        Objects.requireNonNull(acceptedBy, "acceptedBy cannot be null");
        Objects.requireNonNull(acceptedAt, "acceptedAt cannot be null");
        Objects.requireNonNull(reason, "reason cannot be null");
        reason = reason.trim();
        if (reason.isEmpty()) throw new IllegalArgumentException("reason cannot be blank");
    }
}
