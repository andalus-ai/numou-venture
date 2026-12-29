package tech.kayys.numou.venture.application;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.venture.domain.*;
import tech.kayys.numou.venture.application.port.out.*;
import tech.kayys.numou.venture.application.service.VentureApplicationService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class VentureApplicationServiceTest {
    private static final UUID TENANT = UUID.randomUUID();
    private static final UUID OTHER_TENANT = UUID.randomUUID();
    private static final UUID ACTOR = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-29T00:00:00Z");

    @Test
    void registerPersistsAggregateAndAppendsOutboxWithinUnitOfWork() {
        Fixture fixture = new Fixture();
        Venture result = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");

        assertEquals(VentureStatus.PROPOSED, result.status());
        assertEquals(result, fixture.repository.findById(fixture.context, result.id()).orElseThrow());
        assertEquals(1, fixture.outbox.size());
        assertEquals("VentureRegistered", fixture.outbox.getFirst().eventType());
        assertEquals(result.revision(), fixture.outbox.getFirst().aggregateRevision());
        assertEquals(TENANT, fixture.outbox.getFirst().tenantId());
    }

    @Test
    void sourceFormationPinsAcceptedRevisionAndDeduplicatesAcrossCommandKeys() {
        Fixture fixture = new Fixture();
        VentureFormationSource source = new VentureFormationSource(
                "deal", "accepted-deal", "deal-123", 7);

        Venture first = fixture.service.formFromSource(fixture.context, "formation-1", "deal-123:r7",
                profile("Formed venture"), source, "Accepted formation decision");

        assertEquals(VentureStatus.PROPOSED, first.status());
        assertNotNull(first.formationOrigin());
        assertEquals(source, first.formationOrigin().source());
        assertEquals(ACTOR, first.formationOrigin().acceptedBy());
        assertEquals("Accepted formation decision", first.formationOrigin().reason());
        assertEquals("VentureFormedFromSource", fixture.outbox.getFirst().eventType());
        assertEquals(first.formationOrigin(), fixture.outbox.getFirst().formationOrigin());

        Venture replayWithAnotherCommandKey = fixture.service.formFromSource(
                fixture.context, "formation-retry", "deal-123:r7",
                profile("Ignored duplicate payload"), source, "Duplicate delivery");

        assertEquals(first.id(), replayWithAnotherCommandKey.id());
        assertEquals(1, fixture.rows.size());
        assertEquals(1, fixture.outbox.size());
        assertEquals(2, fixture.receipts.size());

        VentureFormationSource changedRevision = new VentureFormationSource(
                "deal", "accepted-deal", "deal-123", 8);
        assertThrows(IllegalStateException.class, () -> fixture.service.formFromSource(
                fixture.context, "formation-stale", "deal-123:r8",
                profile("Changed source"), changedRevision, "Changed source revision"));
        assertEquals(1, fixture.rows.size());
        assertEquals(1, fixture.outbox.size());
    }

    @Test
    void repeatedCommandKeyAndFingerprintReplaysOriginalResultWithoutDuplicateWrites() {
        Fixture fixture = new Fixture();
        Venture first = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");
        Venture replay = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");

        assertEquals(first.id(), replay.id());
        assertEquals(1, fixture.rows.size());
        assertEquals(1, fixture.outbox.size());
    }

    @Test
    void sameIdempotencyKeyWithDifferentFingerprintIsRejected() {
        Fixture fixture = new Fixture();
        fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");

        assertThrows(IllegalStateException.class, () -> fixture.service.register(
                fixture.context, "register-1", "profile:v2", profile("Changed"), "Changed request"));
        assertEquals(1, fixture.rows.size());
        assertEquals(1, fixture.outbox.size());
    }

    @Test
    void idempotencyKeysAreScopedToTenant() {
        Fixture fixture = new Fixture();
        Venture first = fixture.service.register(fixture.context, "same-key", "profile:v1",
                profile("Tenant one"), "Initial registration");
        VentureCommandContext otherContext = new VentureCommandContext(OTHER_TENANT, ACTOR, "corr-2");
        Venture second = fixture.service.register(otherContext, "same-key", "profile:v1",
                profile("Tenant two"), "Initial registration");

        assertNotEquals(first.id(), second.id());
        assertEquals(2, fixture.rows.size());
        assertTrue(fixture.repository.findById(fixture.context, second.id()).isEmpty());
        assertTrue(fixture.repository.findById(otherContext, first.id()).isEmpty());
        assertEquals(2, fixture.outbox.size());
    }

    @Test
    void outboxFailureRollsBackAggregateAndIdempotencyReceipt() {
        Fixture fixture = new Fixture();
        fixture.failOutbox = true;

        assertThrows(IllegalStateException.class, () -> fixture.service.register(
                fixture.context, "register-rollback", "profile:v1",
                profile("Example"), "Initial registration"));
        assertTrue(fixture.rows.isEmpty());
        assertTrue(fixture.outbox.isEmpty());
        assertTrue(fixture.receipts.isEmpty());

        fixture.failOutbox = false;
        Venture retry = fixture.service.register(fixture.context, "register-rollback", "profile:v1",
                profile("Example"), "Initial registration");
        assertEquals(VentureStatus.PROPOSED, retry.status());
        assertEquals(1, fixture.rows.size());
        assertEquals(1, fixture.outbox.size());
    }

    @Test
    void outboxFailureRollsBackAnExistingAggregateMutationAndReceipt() {
        Fixture fixture = new Fixture();
        Venture created = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");
        fixture.failOutbox = true;

        assertThrows(IllegalStateException.class, () -> fixture.service.transition(
                fixture.context, created.id(), 1, "transition-1", "status:forming",
                VentureStatus.FORMING, "Formation started"));

        Venture unchanged = fixture.repository.findById(fixture.context, created.id()).orElseThrow();
        assertEquals(1, unchanged.revision());
        assertEquals(VentureStatus.PROPOSED, unchanged.status());
        assertEquals(1, fixture.outbox.size());
        assertEquals(1, fixture.receipts.size());

        fixture.failOutbox = false;
        Venture retry = fixture.service.transition(fixture.context, created.id(), 1,
                "transition-1", "status:forming", VentureStatus.FORMING, "Formation started");
        assertEquals(2, retry.revision());
        assertEquals(VentureStatus.FORMING, retry.status());
        assertEquals(2, fixture.outbox.size());
        assertEquals(2, fixture.receipts.size());
    }

    @Test
    void profileMutationUsesExpectedRevisionAndEmitsRevisionedEvent() {
        Fixture fixture = new Fixture();
        Venture created = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");

        Venture updated = fixture.service.reviseProfile(fixture.context, created.id(), 1,
                "revise-1", "profile:v2", profile("Renamed"), "Name correction");

        assertEquals(2, updated.revision());
        assertEquals("Renamed", updated.profile().name());
        assertEquals("VentureProfileRevised", fixture.outbox.getLast().eventType());
        assertEquals(2, fixture.outbox.getLast().aggregateRevision());
        assertThrows(OptimisticVentureConflictException.class, () ->
                fixture.service.reviseProfile(fixture.context, created.id(), 1,
                        "revise-stale", "profile:v3", profile("Stale"), "Stale update"));
        assertEquals(2, fixture.outbox.size());
    }

    @Test
    void lifecycleTransitionAndReferenceCommandsPersistTheirOwnEvents() {
        Fixture fixture = new Fixture();
        Venture created = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");

        Venture forming = fixture.service.transition(fixture.context, created.id(), 1,
                "transition-1", "status:forming", VentureStatus.FORMING, "Formation started");
        Venture linked = fixture.service.linkReference(fixture.context, forming.id(), 2,
                "link-1", "reference:partnership:123", "partnership", "Partnership", "123",
                "Collaboration established");

        assertEquals(3, linked.revision());
        assertEquals("VentureLifecycleTransitioned", fixture.outbox.get(1).eventType());
        assertEquals("VentureReferenceLinked", fixture.outbox.get(2).eventType());
        assertEquals(1, linked.references().size());
    }

    @Test
    void unlinkCommandPreservesReferenceHistoryAndEmitsUnlinkEvent() {
        Fixture fixture = new Fixture();
        Venture created = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");
        Venture linked = fixture.service.linkReference(fixture.context, created.id(), 1,
                "link-1", "reference:partnership:123", "partnership", "Partnership", "123",
                "Collaboration established");
        UUID referenceId = linked.references().getFirst().referenceId();

        Venture unlinked = fixture.service.unlinkReference(fixture.context, linked.id(), 2,
                "unlink-1", "unlink:partnership:123", referenceId, "Collaboration ended");

        assertEquals(3, unlinked.revision());
        assertEquals(1, unlinked.references().size());
        VentureReference history = unlinked.references().getFirst();
        assertEquals(referenceId, history.referenceId());
        assertFalse(history.isActive());
        assertEquals(ACTOR, history.unlinkedBy());
        assertEquals("Collaboration ended", history.unlinkReason());
        assertEquals("VentureReferenceUnlinked", fixture.outbox.getLast().eventType());
        assertEquals(3, fixture.outbox.getLast().aggregateRevision());
    }

    @Test
    void readsAreTenantScopedAndDoNotExposeAnotherTenantsVenture() {
        Fixture fixture = new Fixture();
        Venture created = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile("Example"), "Initial registration");
        VentureCommandContext otherContext = new VentureCommandContext(OTHER_TENANT, ACTOR, "corr-2");

        assertEquals(created, fixture.service.get(fixture.context, created.id()));
        assertThrows(IllegalArgumentException.class,
                () -> fixture.service.get(otherContext, created.id()));
    }

    @Test
    void authorizationIsRequiredForCommandsAndReads() {
        Fixture fixture = new Fixture();
        fixture.allow = false;

        assertThrows(SecurityException.class, () -> fixture.service.register(
                fixture.context, "register-1", "profile:v1", profile("Example"), "Initial registration"));
        assertThrows(SecurityException.class, () -> fixture.service.get(
                fixture.context, VentureId.generate()));
        assertTrue(fixture.rows.isEmpty());
        assertTrue(fixture.outbox.isEmpty());
    }

    private static VentureProfile profile(String name) {
        return new VentureProfile(name, "Purpose", "Scope", "", Map.of());
    }

    private static final class Fixture {
        final Map<String, Venture> rows = new HashMap<>();
        final List<VentureEvent> outbox = new ArrayList<>();
        final Map<String, Receipt> receipts = new HashMap<>();
        final Repository repository = new Repository();
        boolean allow = true;
        boolean failOutbox;
        final VentureCommandContext context = new VentureCommandContext(TENANT, ACTOR, "corr-1");
        final VentureApplicationService service = new VentureApplicationService(
                this::inTransaction,
                (ctx, action, id) -> { if (!allow) throw new SecurityException("denied"); },
                StandardVentureLifecyclePolicy.INSTANCE,
                Clock.fixed(NOW, ZoneOffset.UTC));

        private <T> T inTransaction(Function<VentureTransaction, T> work) {
            Map<String, Venture> rowsBefore = new HashMap<>(rows);
            List<VentureEvent> outboxBefore = new ArrayList<>(outbox);
            Map<String, Receipt> receiptsBefore = new HashMap<>(receipts);
            try {
                return work.apply(new VentureTransaction() {
                    @Override public VentureRepository ventures() { return repository; }
                    @Override public VentureOutbox outbox() {
                        return event -> {
                            if (failOutbox) throw new IllegalStateException("simulated outbox failure");
                            outbox.add(event);
                        };
                    }
                    @Override public VentureIdempotency idempotency() {
                        return new VentureIdempotency() {
                            @Override
                            public <R> R execute(UUID tenantId, String key, String fingerprint,
                                                  java.util.function.Supplier<R> operation) {
                                String receiptKey = tenantId + ":" + key;
                                Receipt existing = receipts.get(receiptKey);
                                if (existing != null) {
                                    if (!existing.fingerprint().equals(fingerprint)) {
                                        throw new IllegalStateException("idempotency key reused with another fingerprint");
                                    }
                                    @SuppressWarnings("unchecked") R replay = (R) existing.result();
                                    return replay;
                                }
                                R result = operation.get();
                                receipts.put(receiptKey, new Receipt(fingerprint, result));
                                return result;
                            }
                        };
                    }
                });
            } catch (RuntimeException | Error failure) {
                rows.clear();
                rows.putAll(rowsBefore);
                outbox.clear();
                outbox.addAll(outboxBefore);
                receipts.clear();
                receipts.putAll(receiptsBefore);
                throw failure;
            }
        }

        final class Repository implements VentureRepository {
            @Override public Optional<Venture> findById(VentureCommandContext ctx, VentureId id) {
                return Optional.ofNullable(rows.get(ctx.tenantId() + ":" + id));
            }
            @Override public Optional<Venture> findByFormationSource(VentureCommandContext ctx,
                                                                        VentureFormationSource source) {
                return rows.values().stream()
                        .filter(venture -> venture.tenantId().equals(ctx.tenantId()))
                        .filter(venture -> venture.formationOrigin() != null)
                        .filter(venture -> venture.formationOrigin().source().sameResource(source))
                        .findFirst();
            }
            @Override public void insert(Venture venture) {
                String key = venture.tenantId() + ":" + venture.id();
                if (rows.putIfAbsent(key, venture) != null) throw new IllegalStateException("duplicate");
            }
            @Override public boolean insertIfFormationSourceAbsent(Venture venture) {
                VentureFormationSource source = venture.formationOrigin().source();
                boolean exists = rows.values().stream()
                        .filter(current -> current.tenantId().equals(venture.tenantId()))
                        .filter(current -> current.formationOrigin() != null)
                        .anyMatch(current -> current.formationOrigin().source().sameResource(source));
                if (exists) return false;
                insert(venture);
                return true;
            }
            @Override public void save(Venture venture, long expectedRevision) {
                String key = venture.tenantId() + ":" + venture.id();
                Venture current = rows.get(key);
                if (current == null || current.revision() != expectedRevision) {
                    throw new OptimisticVentureConflictException(expectedRevision,
                            current == null ? 0 : current.revision());
                }
                rows.put(key, venture);
            }
        }
    }

    private record Receipt(String fingerprint, Object result) {}
}
