package tech.kayys.numou.venture.application.port.out;
import tech.kayys.numou.venture.application.VentureCommandContext;

import tech.kayys.numou.venture.domain.Venture;
import tech.kayys.numou.venture.domain.VentureId;
import tech.kayys.numou.venture.domain.VentureFormationSource;

import java.util.Optional;

/** Tenant-scoped persistence port. Implementations must enforce tenant predicates on every operation. */
public interface VentureRepository {
    Optional<Venture> findById(VentureCommandContext context, VentureId ventureId);

    /** Find an existing formation by source resource identity, independent of source revision. */
    Optional<Venture> findByFormationSource(VentureCommandContext context, VentureFormationSource source);

    /** Insert a new aggregate. */
    void insert(Venture venture);

    /**
     * Atomically insert a source-formed aggregate only when no Venture already owns that
     * tenant + source-resource identity. Returns false on an existing source identity.
     * Implementations must back this with a database uniqueness constraint or equivalent
     * atomic primitive; a read-then-write check is insufficient.
     */
    boolean insertIfFormationSourceAbsent(Venture venture);

    /** Persist only if the stored aggregate revision equals expectedRevision. */
    void save(Venture venture, long expectedRevision);
}
