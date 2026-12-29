package tech.kayys.numou.venture.application.port.in;

import tech.kayys.numou.venture.application.VentureCommandContext;
import tech.kayys.numou.venture.domain.Venture;
import tech.kayys.numou.venture.domain.VentureId;

/** Driving port for Venture queries. */
public interface VentureQueries {
    Venture get(VentureCommandContext context, VentureId id);
}
