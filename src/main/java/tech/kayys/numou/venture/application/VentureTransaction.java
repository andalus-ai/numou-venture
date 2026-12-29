package tech.kayys.numou.venture.application;

/** Transaction-scoped ports. All writes made through this object share one transaction. */
public interface VentureTransaction {
    VentureRepository ventures();
    VentureOutbox outbox();
    VentureIdempotency idempotency();
}
