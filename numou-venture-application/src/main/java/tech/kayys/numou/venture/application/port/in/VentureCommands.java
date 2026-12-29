package tech.kayys.numou.venture.application.port.in;

import tech.kayys.numou.venture.application.VentureCommandContext;
import tech.kayys.numou.venture.domain.Venture;
import tech.kayys.numou.venture.domain.VentureId;
import tech.kayys.numou.venture.domain.VentureProfile;
import tech.kayys.numou.venture.domain.VentureStatus;
import tech.kayys.numou.venture.domain.VentureFormationSource;

import java.util.UUID;

/** Driving port for commands that change Venture state. */
public interface VentureCommands {
    Venture register(VentureCommandContext context, String idempotencyKey,
                     String fingerprint, VentureProfile profile, String reason);

    Venture formFromSource(VentureCommandContext context, String idempotencyKey,
                           String fingerprint, VentureProfile profile,
                           VentureFormationSource source, String reason);

    Venture reviseProfile(VentureCommandContext context, VentureId id, long expectedRevision,
                          String idempotencyKey, String fingerprint,
                          VentureProfile profile, String reason);

    Venture transition(VentureCommandContext context, VentureId id, long expectedRevision,
                       String idempotencyKey, String fingerprint,
                       VentureStatus target, String reason);

    Venture linkReference(VentureCommandContext context, VentureId id, long expectedRevision,
                          String idempotencyKey, String fingerprint, String capability,
                          String resourceType, String resourceId, String reason);

    Venture unlinkReference(VentureCommandContext context, VentureId id, long expectedRevision,
                            String idempotencyKey, String fingerprint,
                            UUID referenceId, String reason);
}
