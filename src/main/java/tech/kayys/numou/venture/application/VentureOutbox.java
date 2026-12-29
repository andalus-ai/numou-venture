package tech.kayys.numou.venture.application;

/** Append port. Adapter must persist this record in the same transaction as aggregate and idempotency writes. */
@FunctionalInterface
public interface VentureOutbox {
    void append(VentureEvent event);
}
