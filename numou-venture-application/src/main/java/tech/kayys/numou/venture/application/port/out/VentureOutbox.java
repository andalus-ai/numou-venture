package tech.kayys.numou.venture.application.port.out;
import tech.kayys.numou.venture.application.VentureEvent;

/** Append port. Adapter must persist this record in the same transaction as aggregate and idempotency writes. */
@FunctionalInterface
public interface VentureOutbox {
    void append(VentureEvent event);
}
