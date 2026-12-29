package tech.kayys.numou.venture.application;

import tech.kayys.numou.venture.domain.VentureId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Small capability-owned event payload; transport envelope/versioning belongs to an adapter contract. */
public record VentureEvent(
        String eventType,
        UUID tenantId,
        VentureId ventureId,
        long aggregateRevision,
        UUID actorId,
        String correlationId,
        Instant occurredAt
) {
    public VentureEvent {
        Objects.requireNonNull(eventType, "eventType cannot be null");
        Objects.requireNonNull(tenantId, "tenantId cannot be null");
        Objects.requireNonNull(ventureId, "ventureId cannot be null");
        Objects.requireNonNull(actorId, "actorId cannot be null");
        Objects.requireNonNull(occurredAt, "occurredAt cannot be null");
        if (aggregateRevision < 1) throw new IllegalArgumentException("aggregateRevision must be positive");
    }
}
