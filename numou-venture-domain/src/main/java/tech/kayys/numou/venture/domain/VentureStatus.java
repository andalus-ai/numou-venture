package tech.kayys.numou.venture.domain;

/** Lifecycle of the undertaking; independent from its contracts, partnerships and projects. */
public enum VentureStatus {
    PROPOSED,
    FORMING,
    READY,
    ACTIVE,
    SUSPENDED,
    COMPLETING,
    COMPLETED,
    DISSOLVED,
    CANCELLED;

    public boolean isTerminal() {
        return this == DISSOLVED || this == CANCELLED;
    }
}
