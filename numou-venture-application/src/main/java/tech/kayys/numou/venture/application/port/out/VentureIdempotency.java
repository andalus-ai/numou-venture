package tech.kayys.numou.venture.application.port.out;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Tenant-scoped command idempotency port.
 * A durable adapter must atomically persist the result receipt with aggregate and outbox writes,
 * replay the original result for the same key/fingerprint, and reject key reuse with another fingerprint.
 */
@FunctionalInterface
public interface VentureIdempotency {
    <T> T execute(UUID tenantId, String key, String fingerprint, Supplier<T> operation);
}
