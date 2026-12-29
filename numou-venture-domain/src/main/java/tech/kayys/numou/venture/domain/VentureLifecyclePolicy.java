package tech.kayys.numou.venture.domain;

/** Versioned policy hook; implementations can narrow or extend the default transition graph. */
public interface VentureLifecyclePolicy {
    String version();

    boolean allows(VentureStatus from, VentureStatus to);
}
