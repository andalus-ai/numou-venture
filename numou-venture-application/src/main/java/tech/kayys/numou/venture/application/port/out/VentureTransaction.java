package tech.kayys.numou.venture.application.port.out;

import tech.kayys.numou.venture.application.VentureEvent;

/** Transaction-scoped ports. All writes made through this object share one transaction. */
public interface VentureTransaction {
    VentureRepository ventures();
    VentureOutbox outbox();
    VentureIdempotency idempotency();
}
