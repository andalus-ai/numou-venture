package tech.kayys.numou.venture.application.port.out;

import tech.kayys.numou.venture.application.VentureEvent;

import java.util.function.Function;

/** Executes the callback atomically; adapter must roll back aggregate, idempotency and outbox writes together. */
@FunctionalInterface
public interface VentureUnitOfWork {
    <T> T execute(Function<VentureTransaction, T> work);
}
