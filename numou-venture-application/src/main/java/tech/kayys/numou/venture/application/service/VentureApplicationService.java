package tech.kayys.numou.venture.application.service;

import tech.kayys.numou.venture.application.*;
import tech.kayys.numou.venture.application.port.in.VentureCommands;
import tech.kayys.numou.venture.application.port.in.VentureQueries;
import tech.kayys.numou.venture.application.port.out.*;

import tech.kayys.numou.venture.domain.*;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Application use-case implementation. All infrastructure interaction is expressed through
 * application-owned outbound ports; concrete adapters are supplied by a hosting composition.
 */
public final class VentureApplicationService implements VentureCommands, VentureQueries {
    private final VentureUnitOfWork unitOfWork;
    private final VentureAccessPolicy accessPolicy;
    private final VentureLifecyclePolicy lifecyclePolicy;
    private final Clock clock;

    public VentureApplicationService(VentureUnitOfWork unitOfWork, VentureAccessPolicy accessPolicy,
                                     VentureLifecyclePolicy lifecyclePolicy, Clock clock) {
        this.unitOfWork = Objects.requireNonNull(unitOfWork);
        this.accessPolicy = Objects.requireNonNull(accessPolicy);
        this.lifecyclePolicy = Objects.requireNonNull(lifecyclePolicy);
        this.clock = Objects.requireNonNull(clock);
    }

    public Venture register(VentureCommandContext context, String idempotencyKey,
                           String fingerprint, VentureProfile profile, String reason) {
        Objects.requireNonNull(context);
        return unitOfWork.execute(tx -> {
            accessPolicy.authorize(context, VentureAction.REGISTER, null);
            return tx.idempotency().execute(context.tenantId(), idempotencyKey, fingerprint, () -> {
                Instant now = clock.instant();
                Venture venture = Venture.register(context.tenantId(), VentureId.generate(),
                        profile, context.actorId(), reason, now);
                tx.ventures().insert(venture);
                tx.outbox().append(event("VentureRegistered", context, venture, now));
                return venture;
            });
        });
    }

    /**
     * Accepts a source-owned formation decision without importing the source capability.
     * The source resource identity is unique per tenant; the accepted source revision is pinned.
     */
    public Venture formFromSource(VentureCommandContext context, String idempotencyKey,
                                  String fingerprint, VentureProfile profile,
                                  VentureFormationSource source, String reason) {
        Objects.requireNonNull(context);
        Objects.requireNonNull(source);
        return unitOfWork.execute(tx -> {
            accessPolicy.authorize(context, VentureAction.FORM_FROM_SOURCE, null);
            return tx.idempotency().execute(context.tenantId(), idempotencyKey, fingerprint, () -> {
                Venture existing = tx.ventures().findByFormationSource(context, source).orElse(null);
                if (existing != null) {
                    requireSameSourceRevision(existing, source);
                    return existing;
                }

                Instant now = clock.instant();
                Venture venture = Venture.registerFromSource(context.tenantId(), VentureId.generate(),
                        profile, context.actorId(), reason, source, now);
                if (!tx.ventures().insertIfFormationSourceAbsent(venture)) {
                    Venture concurrent = tx.ventures().findByFormationSource(context, source)
                            .orElseThrow(() -> new IllegalStateException(
                                    "formation source conflict occurred but the existing Venture is not visible"));
                    requireSameSourceRevision(concurrent, source);
                    return concurrent;
                }
                tx.outbox().append(event("VentureFormedFromSource", context, venture, now,
                        venture.formationOrigin()));
                return venture;
            });
        });
    }

    private void requireSameSourceRevision(Venture existing, VentureFormationSource source) {
        VentureFormationOrigin origin = existing.formationOrigin();
        if (origin == null || !origin.source().sameResource(source)) {
            throw new IllegalStateException("formation source identity is inconsistent");
        }
        if (origin.source().sourceRevision() != source.sourceRevision()) {
            throw new IllegalStateException("formation source revision differs from the accepted revision");
        }
    }

    public Venture reviseProfile(VentureCommandContext context, VentureId id, long expectedRevision,
                                 String idempotencyKey, String fingerprint,
                                 VentureProfile profile, String reason) {
        return mutate(context, id, VentureAction.REVISE_PROFILE, idempotencyKey, fingerprint,
                tx -> {
                    Venture current = require(tx, context, id);
                    Venture updated = current.reviseProfile(expectedRevision, profile, context.actorId(),
                            reason, clock.instant());
                    tx.ventures().save(updated, expectedRevision);
                    tx.outbox().append(event("VentureProfileRevised", context, updated, updated.updatedAt()));
                    return updated;
                });
    }

    public Venture transition(VentureCommandContext context, VentureId id, long expectedRevision,
                              String idempotencyKey, String fingerprint,
                              VentureStatus target, String reason) {
        return mutate(context, id, VentureAction.TRANSITION, idempotencyKey, fingerprint,
                tx -> {
                    Venture current = require(tx, context, id);
                    Venture updated = current.transition(expectedRevision, target, context.actorId(),
                            reason, lifecyclePolicy, clock.instant());
                    tx.ventures().save(updated, expectedRevision);
                    tx.outbox().append(event("VentureLifecycleTransitioned", context, updated, updated.updatedAt()));
                    return updated;
                });
    }

    public Venture linkReference(VentureCommandContext context, VentureId id, long expectedRevision,
                                 String idempotencyKey, String fingerprint, String capability,
                                 String resourceType, String resourceId, String reason) {
        return mutate(context, id, VentureAction.LINK_REFERENCE, idempotencyKey, fingerprint,
                tx -> {
                    Venture current = require(tx, context, id);
                    Venture updated = current.linkReference(expectedRevision, capability, resourceType,
                            resourceId, context.actorId(), reason, clock.instant());
                    tx.ventures().save(updated, expectedRevision);
                    tx.outbox().append(event("VentureReferenceLinked", context, updated, updated.updatedAt()));
                    return updated;
                });
    }

    public Venture unlinkReference(VentureCommandContext context, VentureId id, long expectedRevision,
                                   String idempotencyKey, String fingerprint,
                                   java.util.UUID referenceId, String reason) {
        return mutate(context, id, VentureAction.UNLINK_REFERENCE, idempotencyKey, fingerprint,
                tx -> {
                    Venture current = require(tx, context, id);
                    Venture updated = current.unlinkReference(expectedRevision, referenceId,
                            context.actorId(), reason, clock.instant());
                    tx.ventures().save(updated, expectedRevision);
                    tx.outbox().append(event("VentureReferenceUnlinked", context, updated, updated.updatedAt()));
                    return updated;
                });
    }

    public Venture get(VentureCommandContext context, VentureId id) {
        accessPolicy.authorize(context, VentureAction.READ, id);
        return unitOfWork.execute(tx -> require(tx, context, id));
    }

    private Venture mutate(VentureCommandContext context, VentureId id, VentureAction action,
                           String key, String fingerprint,
                           java.util.function.Function<VentureTransaction, Venture> operation) {
        Objects.requireNonNull(context);
        Objects.requireNonNull(id);
        return unitOfWork.execute(tx -> {
            accessPolicy.authorize(context, action, id);
            return tx.idempotency().execute(context.tenantId(), key, fingerprint,
                    () -> operation.apply(tx));
        });
    }

    private Venture require(VentureTransaction tx, VentureCommandContext context, VentureId id) {
        return tx.ventures().findById(context, id)
                .orElseThrow(() -> new IllegalArgumentException("venture not found"));
    }

    private VentureEvent event(String type, VentureCommandContext context, Venture venture, Instant at) {
        return event(type, context, venture, at, null);
    }

    private VentureEvent event(String type, VentureCommandContext context, Venture venture, Instant at,
                               VentureFormationOrigin formationOrigin) {
        return new VentureEvent(type, context.tenantId(), venture.id(), venture.revision(),
                context.actorId(), context.correlationId(), at, formationOrigin);
    }
}
