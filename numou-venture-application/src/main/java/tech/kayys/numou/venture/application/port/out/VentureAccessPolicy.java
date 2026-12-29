package tech.kayys.numou.venture.application.port.out;

import tech.kayys.numou.venture.application.VentureAction;
import tech.kayys.numou.venture.application.VentureCommandContext;

import tech.kayys.numou.venture.domain.VentureId;

/** Adapter-backed authorization decision; implementations must fail closed. */
@FunctionalInterface
public interface VentureAccessPolicy {
    void authorize(VentureCommandContext context, VentureAction action, VentureId ventureId);
}
