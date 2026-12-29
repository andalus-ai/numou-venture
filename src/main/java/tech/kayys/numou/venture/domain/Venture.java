package tech.kayys.numou.venture.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable Venture aggregate. Tenant and actor values are UUIDs at this
 * dependency-free boundary; adapters must bind them to canonical Foundation
 * TenantId and trusted actor context before invoking application use cases.
 */
public final class Venture {
    private final UUID tenantId;
    private final VentureId id;
    private final VentureStatus status;
    private final long revision;
    private final List<VentureProfileRevision> profileRevisions;
    private final List<VentureReference> references;
    private final List<LifecycleDecision> lifecycleDecisions;
    private final Instant createdAt;
    private final Instant updatedAt;

    private Venture(UUID tenantId, VentureId id, VentureStatus status, long revision,
                    List<VentureProfileRevision> profileRevisions, List<VentureReference> references,
                    List<LifecycleDecision> lifecycleDecisions, Instant createdAt, Instant updatedAt) {
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId cannot be null");
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.status = Objects.requireNonNull(status, "status cannot be null");
        if (revision < 1) throw new IllegalArgumentException("revision must be positive");
        this.revision = revision;
        this.profileRevisions = List.copyOf(profileRevisions);
        this.references = List.copyOf(references);
        this.lifecycleDecisions = List.copyOf(lifecycleDecisions);
        if (this.profileRevisions.isEmpty()) throw new IllegalArgumentException("profile history cannot be empty");
        if (this.profileRevisions.get(this.profileRevisions.size() - 1).version() != this.profileRevisions.size()) {
            throw new IllegalArgumentException("profile revisions must be contiguous and ordered");
        }
        Objects.requireNonNull(createdAt, "createdAt cannot be null");
        Objects.requireNonNull(updatedAt, "updatedAt cannot be null");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt cannot precede createdAt");
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Venture register(UUID tenantId, VentureId id, VentureProfile profile,
                                   UUID actorId, String reason, Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        var initialProfile = new VentureProfileRevision(1, profile, actorId, reason, at);
        return new Venture(tenantId, id, VentureStatus.PROPOSED, 1,
                List.of(initialProfile), List.of(), List.of(), at, at);
    }

    public Venture reviseProfile(long expectedRevision, VentureProfile profile,
                                 UUID actorId, String reason, Instant at) {
        checkRevision(expectedRevision);
        requireMutable(at);
        var nextProfiles = new ArrayList<>(profileRevisions);
        nextProfiles.add(new VentureProfileRevision(nextProfiles.size() + 1, profile, actorId, reason, at));
        return copy(status, nextProfiles, references, lifecycleDecisions, at);
    }

    public Venture transition(long expectedRevision, VentureStatus target, UUID actorId,
                              String reason, VentureLifecyclePolicy policy, Instant at) {
        checkRevision(expectedRevision);
        Objects.requireNonNull(target, "target cannot be null");
        Objects.requireNonNull(policy, "policy cannot be null");
        requireTransitionable(at);
        if (!policy.allows(status, target)) {
            throw new IllegalStateException("transition is not allowed: " + status + " -> " + target);
        }
        long nextRevision = Math.addExact(revision, 1);
        var decisions = new ArrayList<>(lifecycleDecisions);
        decisions.add(new LifecycleDecision(nextRevision, status, target, actorId,
                reason, policy.version(), at));
        return copy(target, profileRevisions, references, decisions, at);
    }

    public Venture linkReference(long expectedRevision, String capability, String resourceType,
                                 String resourceId, UUID actorId, String reason, Instant at) {
        checkRevision(expectedRevision);
        requireMutable(at);
        VentureReference candidate = VentureReference.link(
                capability, resourceType, resourceId, actorId, reason, at);
        boolean duplicate = references.stream().anyMatch(reference -> reference.isActive()
                && reference.capability().equals(candidate.capability())
                && reference.resourceType().equals(candidate.resourceType())
                && reference.resourceId().equals(candidate.resourceId()));
        if (duplicate) throw new IllegalStateException("an active reference to this resource already exists");
        var nextReferences = new ArrayList<>(references);
        nextReferences.add(candidate);
        return copy(status, profileRevisions, nextReferences, lifecycleDecisions, at);
    }

    public Venture unlinkReference(long expectedRevision, UUID referenceId,
                                   UUID actorId, String reason, Instant at) {
        checkRevision(expectedRevision);
        requireMutable(at);
        Objects.requireNonNull(referenceId, "referenceId cannot be null");
        var nextReferences = new ArrayList<>(references);
        int index = -1;
        for (int i = 0; i < nextReferences.size(); i++) {
            if (nextReferences.get(i).referenceId().equals(referenceId) && nextReferences.get(i).isActive()) {
                index = i;
                break;
            }
        }
        if (index < 0) throw new IllegalStateException("active venture reference was not found");
        nextReferences.set(index, nextReferences.get(index).unlink(actorId, reason, at));
        return copy(status, profileRevisions, nextReferences, lifecycleDecisions, at);
    }

    private Venture copy(VentureStatus nextStatus, List<VentureProfileRevision> nextProfiles,
                         List<VentureReference> nextReferences, List<LifecycleDecision> nextDecisions,
                         Instant at) {
        return new Venture(tenantId, id, nextStatus, Math.addExact(revision, 1),
                nextProfiles, nextReferences, nextDecisions, createdAt, at);
    }

    private void checkRevision(long expectedRevision) {
        if (expectedRevision != revision) {
            throw new OptimisticVentureConflictException(expectedRevision, revision);
        }
    }

    private void requireMutable(Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        if (status == VentureStatus.COMPLETED || status.isTerminal()) {
            throw new IllegalStateException("completed or terminal venture content cannot be changed");
        }
        if (at.isBefore(updatedAt)) throw new IllegalArgumentException("operation time cannot precede updatedAt");
    }

    private void requireTransitionable(Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        if (status.isTerminal()) throw new IllegalStateException("terminal venture cannot transition");
        if (at.isBefore(updatedAt)) throw new IllegalArgumentException("operation time cannot precede updatedAt");
    }

    public UUID tenantId() { return tenantId; }
    public VentureId id() { return id; }
    public VentureStatus status() { return status; }
    public long revision() { return revision; }
    public VentureProfile profile() { return profileRevisions.get(profileRevisions.size() - 1).profile(); }
    public List<VentureProfileRevision> profileRevisions() { return profileRevisions; }
    public List<VentureReference> references() { return references; }
    public List<LifecycleDecision> lifecycleDecisions() { return lifecycleDecisions; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
