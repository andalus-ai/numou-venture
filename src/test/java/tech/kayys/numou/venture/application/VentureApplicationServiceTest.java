package tech.kayys.numou.venture.application;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.venture.domain.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class VentureApplicationServiceTest {
    private static final UUID TENANT = UUID.randomUUID();
    private static final UUID ACTOR = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-29T00:00:00Z");

    @Test
    void registerPersistsAggregateAndAppendsOutboxWithinUnitOfWork() {
        Fixture fixture = new Fixture();
        Venture result = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile(), "Initial registration");

        assertEquals(VentureStatus.PROPOSED, result.status());
        assertEquals(result, fixture.repository.findById(fixture.context, result.id()).orElseThrow());
        assertEquals(1, fixture.outbox.size());
        assertEquals("VentureRegistered", fixture.outbox.getFirst().eventType());
        assertEquals(result.revision(), fixture.outbox.getFirst().aggregateRevision());
        assertEquals(TENANT, fixture.outbox.getFirst().tenantId());
    }

    @Test
    void repeatedCommandKeyAndFingerprintReplaysOriginalResult() {
        Fixture fixture = new Fixture();
        Venture first = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile(), "Initial registration");
        Venture replay = fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile(), "Initial registration");

        assertEquals(first.id(), replay.id());
        assertEquals(1, fixture.repository.rows.size());
        assertEquals(1, fixture.outbox.size());
    }

    @Test
    void sameIdempotencyKeyWithDifferentFingerprintIsRejected() {
        Fixture fixture = new Fixture();
        fixture.service.register(fixture.context, "register-1", "profile:v1",
                profile(), "Initial registration");

        assertThrows(IllegalStateException.class, () -> fixture.service.register(
                fixture.context, "register-1", "profile:v2", profile(), "Changed request"));
    }

    @Test
    void authorizationIsRequiredBeforeCommandExecution() {
        Fixture fixture = new Fixture();
        fixture.allow = false;

        assertThrows(SecurityException.class, () -> fixture.service.register(
                fixture.context, "register-1", "profile:v1", profile(), "Initial registration"));
        assertTrue(fixture.repository.rows.isEmpty());
        assertTrue(fixture.outbox.isEmpty());
    }

    private static VentureProfile profile() {
        return new VentureProfile("Example", "Purpose", "Scope", "", Map.of());
    }

    private static final class Fixture {
        final Map<String, Venture> rows = new HashMap<>();
        final List<VentureEvent> outbox = new ArrayList<>();
        final Map<String, Receipt> receipts = new HashMap<>();
        final Repository repository = new Repository();
        boolean allow = true;
        final VentureCommandContext context = new VentureCommandContext(TENANT, ACTOR, "corr-1");
        final VentureApplicationService service = new VentureApplicationService(
                new VentureUnitOfWork() {
                    @Override
                    public <T> T execute(Function<VentureTransaction, T> work) {
                        return work.apply(new VentureTransaction() {
                            @Override public VentureRepository ventures() { return repository; }
                            @Override public VentureOutbox outbox() { return outbox::add; }
                            @Override public VentureIdempotency idempotency() {
                                return new VentureIdempotency() {
                                    @Override
                                    public <R> R execute(UUID tenantId, String key, String fingerprint,
                                                          java.util.function.Supplier<R> operation) {
                                        String receiptKey = tenantId + ":" + key;
                                        Receipt existing = receipts.get(receiptKey);
                                        if (existing != null) {
                                            if (!existing.fingerprint.equals(fingerprint)) {
                                                throw new IllegalStateException("idempotency key reused with another fingerprint");
                                            }
                                            @SuppressWarnings("unchecked") R result = (R) existing.result;
                                            return result;
                                        }
                                        R result = operation.get();
                                        receipts.put(receiptKey, new Receipt(fingerprint, result));
                                        return result;
                                    }
                                };
                            }
                        });
                    }
                },
                (ctx, action, id) -> { if (!allow) throw new SecurityException("denied"); },
                StandardVentureLifecyclePolicy.INSTANCE,
                Clock.fixed(NOW, ZoneOffset.UTC));

        final class Repository implements VentureRepository {
            @Override public Optional<Venture> findById(VentureCommandContext ctx, VentureId id) {
                if (!TENANT.equals(ctx.tenantId())) return Optional.empty();
                return Optional.ofNullable(rows.get(ctx.tenantId() + ":" + id));
            }
            @Override public void insert(Venture venture) {
                String key = venture.tenantId() + ":" + venture.id();
                if (rows.putIfAbsent(key, venture) != null) throw new IllegalStateException("duplicate");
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
