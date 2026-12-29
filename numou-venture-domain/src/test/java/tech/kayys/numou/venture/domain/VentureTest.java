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
    void sourceFormationPinsImmutableOriginAndCarriesItAcrossAggregateChanges() {
        VentureFormationSource source = new VentureFormationSource(
                "deal", "accepted-deal", "deal-123", 7);
        Venture venture = Venture.registerFromSource(TENANT, VentureId.generate(),
                profile("Formed Venture"), ACTOR, "Accepted source decision", source, T0);

        assertEquals(source, venture.formationOrigin().source());
        assertEquals(ACTOR, venture.formationOrigin().acceptedBy());
        assertEquals(T0, venture.formationOrigin().acceptedAt());

        Venture revised = venture.reviseProfile(1, profile("Renamed Venture"),
                ACTOR, "Clarified profile", T0.plusSeconds(1));
        assertEquals(venture.formationOrigin(), revised.formationOrigin());
    }

    @Test
    void formationSourceRequiresPositiveRevisionAndNonBlankIdentity() {
        assertThrows(IllegalArgumentException.class,
                () -> new VentureFormationSource("deal", "accepted-deal", "deal-123", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new VentureFormationSource(" ", "accepted-deal", "deal-123", 1));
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
        assertEquals(3, venture.lifecycleDecisions().get(1).aggregateRevision());
        assertEquals(4, venture.lifecycleDecisions().get(2).aggregateRevision());
        assertEquals("venture-lifecycle/1", venture.lifecycleDecisions().get(2).policyVersion());
        Venture activeVenture = venture;
        assertThrows(IllegalStateException.class,
                () -> activeVenture.transition(4, VentureStatus.CANCELLED, ACTOR, "Invalid",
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
        assertFalse(unlinked.references().get(0).isActive());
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

    @Test
    void duplicateActiveReferenceIsRejectedAfterCanonicalization() {
        Venture venture = registered().linkReference(1, "partnership", "Partnership",
                "partnership-123", ACTOR, "First link", T0.plusSeconds(1));
        assertThrows(IllegalStateException.class,
                () -> venture.linkReference(2, " partnership ", "Partnership",
                        "partnership-123", ACTOR, "Duplicate link", T0.plusSeconds(2)));
    }

    @Test
    void unlinkedReferenceCanBeRelinkedAsANewHistoricalAssociation() {
        Venture venture = registered().linkReference(1, "partnership", "Partnership",
                "partnership-123", ACTOR, "First link", T0.plusSeconds(1));
        UUID oldReferenceId = venture.references().get(0).referenceId();
        venture = venture.unlinkReference(2, oldReferenceId, ACTOR,
                "Old relationship ended", T0.plusSeconds(2));
        venture = venture.linkReference(3, "partnership", "Partnership",
                "partnership-123", ACTOR, "New relationship", T0.plusSeconds(3));

        assertEquals(2, venture.references().size());
        assertFalse(venture.references().get(0).isActive());
        assertTrue(venture.references().get(1).isActive());
        assertNotEquals(venture.references().get(0).referenceId(),
                venture.references().get(1).referenceId());
    }

    @Test
    void mixedChangesKeepAggregateRevisionAlignedWithRecordedHistory() {
        Venture venture = registered()
                .reviseProfile(1, profile("Revised"), ACTOR, "Profile correction", T0.plusSeconds(1))
                .transition(2, VentureStatus.FORMING, ACTOR, "Formation", 
                        StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(2))
                .linkReference(3, "partnership", "Partnership", "partnership-123",
                        ACTOR, "Collaboration", T0.plusSeconds(3));

        UUID referenceId = venture.references().getFirst().referenceId();
        venture = venture.unlinkReference(4, referenceId, ACTOR,
                "Collaboration ended", T0.plusSeconds(4));

        assertEquals(5, venture.revision());
        assertEquals(2, venture.profileRevisions().size());
        assertEquals(1, venture.lifecycleDecisions().size());
        assertEquals(3, venture.lifecycleDecisions().getFirst().aggregateRevision());
        assertEquals(1, venture.references().size());
        assertFalse(venture.references().getFirst().isActive());
        assertEquals(T0, venture.createdAt());
        assertEquals(T0.plusSeconds(4), venture.updatedAt());
    }

    @Test
    void completedVentureCanBeDissolvedButCannotHaveItsProfileChanged() {
        Venture venture = registered()
                .transition(1, VentureStatus.FORMING, ACTOR, "Formation started",
                        StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(1))
                .transition(2, VentureStatus.ACTIVE, ACTOR, "Started",
                        StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(2))
                .transition(3, VentureStatus.COMPLETING, ACTOR, "Winding down",
                        StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(3))
                .transition(4, VentureStatus.COMPLETED, ACTOR, "Completed",
                        StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(4));

        assertThrows(IllegalStateException.class,
                () -> venture.reviseProfile(5, profile("Changed"), ACTOR,
                        "Not allowed after completion", T0.plusSeconds(5)));
        Venture dissolved = venture.transition(5, VentureStatus.DISSOLVED, ACTOR,
                "Formal dissolution", StandardVentureLifecyclePolicy.INSTANCE, T0.plusSeconds(5));
        assertEquals(VentureStatus.DISSOLVED, dissolved.status());
    }
}
