package tech.kayys.numou.venture.application;

import java.util.Objects;
import java.util.UUID;

/** Trusted request context supplied by the hosting adapter, never from an untrusted payload. */
public record VentureCommandContext(UUID tenantId, UUID actorId, String correlationId) {
    public VentureCommandContext {
        Objects.requireNonNull(tenantId, "tenantId cannot be null");
        Objects.requireNonNull(actorId, "actorId cannot be null");
        correlationId = correlationId == null || correlationId.isBlank() ? null : correlationId.trim();
    }
}
