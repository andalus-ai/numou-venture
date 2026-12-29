package tech.kayys.numou.venture.domain;

/** Raised when a command was based on a stale aggregate revision. */
public final class OptimisticVentureConflictException extends RuntimeException {
    public OptimisticVentureConflictException(long expected, long actual) {
        super("stale Venture revision: expected " + expected + " but current revision is " + actual);
    }
}
