package tech.kayys.numou.venture.domain;

import java.util.Objects;
import java.util.UUID;

/** Stable identity of a Venture aggregate. */
public record VentureId(UUID value) {
    public VentureId {
        Objects.requireNonNull(value, "value cannot be null");
    }

    public static VentureId generate() {
        return new VentureId(UUID.randomUUID());
    }

    public static VentureId of(UUID value) {
        return new VentureId(value);
    }

    public static VentureId fromString(String value) {
        return new VentureId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
