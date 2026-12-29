package tech.kayys.numou.venture.application.port.out;
import tech.kayys.numou.venture.application.VentureCommandContext;

import tech.kayys.numou.venture.domain.Venture;
import tech.kayys.numou.venture.domain.VentureId;

import java.util.Optional;

/** Tenant-scoped persistence port. Implementations must enforce tenant predicates on every operation. */
public interface VentureRepository {
    Optional<Venture> findById(VentureCommandContext context, VentureId ventureId);

    void insert(Venture venture);

    /** Persist only if the stored aggregate revision equals expectedRevision. */
    void save(Venture venture, long expectedRevision);
}
