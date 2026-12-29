package tech.kayys.numou.venture.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class VentureTest {
    private static final Instant T0 = Instant.parse("2026-12-29T00:00:00Z");
    private static final UUID TENANT = UUID.randomUUID();
    private static final UUID ACTOR = UUID.randomUUID();

    private VentureProfile profile(String name) {
        return new VentureProfile(name, "Build a durable undertaking", "Initial scope", "",
                Map.of("sector", "general"));
    }

    private Venture registered() {
        return Venture.register(TENANT, VentureId.generate(), profile("Example Venture"),
                ACTOR, "Initial registration", T0);
    }

    @Test
    void registrationCreatesProposedRevisionOne() {
        Venture venture = registered();
        assertEquals(TENANT, venture.tenantId());
        assertEquals(VentureStatus.PROPOSED, venture.status());
        assertEquals(1, venture.revision());
        assertEquals(1, venture.profileRevisions().size());
        assertEquals("Example Venture", venture.profile().name());
    }

    @Test
    void profileRevisionIsAppendOnlyAndChecksExpectedRevision() {
        Venture venture = registered();
        Venture revised = venture.reviseProfile(1, profile("Revised Venture"),
                ACTOR, "Clarified identity", T0.plusSeconds(10));

        assertEquals(2, revised.revision());
        assertEquals(2, revised.profileRevisions().size());
        assertEquals("Example Venture", revised.profileRevisions().get(0).profile().name());
        assertEquals("Revised Venture", revised.profile().name());
        assertThrows(OptimisticVentureConflictException.class,
                () -> revised.reviseProfile(1, profile("Stale"), ACTOR, "Stale update", T0.plusSeconds(20)));
    }

    @Test
    void lifecycleTransitionsRecordActorReasonAndPolicyVersion() {
        Venture venture = registered();
        venture = venture.transition(1, VentureStatus.FORMING, ACTOR, "Formation started",
                StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(1));
        venture = venture.transition(2, VentureStatus.READY, ACTOR, "Prerequisites confirmed",
                StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(2));
        venture = venture.transition(3, VentureStatus.ACTIVE, ACTOR, "Authorized to operate",
                StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(3));

        assertEquals(VentureStatus.ACTIVE, venture.status());
        assertEquals(4, venture.revision());
        assertEquals(3, venture.lifecycleDecisions().size());
        assertEquals("venture-lifecycle/1", venture.lifecycleDecisions().get(2).policyVersion());
        assertThrows(IllegalStateException.class,
                () -> venture.transition(4, VentureStatus.CANCELLED, ACTOR, "Invalid",
                        StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(4)));
    }

    @Test
    void referencesAreUnlinkedWithoutErasingTheirHistory() {
        Venture venture = registered().linkReference(1, "partnership", "Partnership",
                "partnership-123", ACTOR, "Collaboration context", T0.plusSeconds(1));
        VentureReference linked = venture.references().get(0);
        Venture unlinked = venture.unlinkReference(2, linked.referenceId(), ACTOR,
                "Relationship ended", T0.plusSeconds(2));

        assertEquals(1, unlinked.references().size());
        assertTrue(unlinked.references().get(0).isActive() == false);
        assertEquals("partnership-123", unlinked.references().get(0).resourceId());
        assertEquals(T0.plusSeconds(2), unlinked.references().get(0).unlinkedAt());
    }

    @Test
    void terminalStatesCannotBeMutated() {
        Venture venture = registered()
                .transition(1, VentureStatus.CANCELLED, ACTOR, "Abandoned",
                        StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(1));
        assertThrows(IllegalStateException.class,
                () -> venture.reviseProfile(2, profile("No change"), ACTOR, "Blocked", T0.plusSeconds(2)));
    }
}
