package tech.kayys.numou.venture.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Append-only link to a record owned by another capability.
 * The referenced aggregate remains authoritative and is never embedded here.
 */
public record VentureReference(
        UUID referenceId,
        String capability,
        String resourceType,
        String resourceId,
        Instant linkedAt,
        UUID linkedBy,
        String linkReason,
        Instant unlinkedAt,
        UUID unlinkedBy,
        String unlinkReason
) {
    public VentureReference {
        Objects.requireNonNull(referenceId, "referenceId cannot be null");
        capability = required(capability, "capability");
        resourceType = required(resourceType, "resourceType");
        resourceId = required(resourceId, "resourceId");
        Objects.requireNonNull(linkedAt, "linkedAt cannot be null");
        Objects.requireNonNull(linkedBy, "linkedBy cannot be null");
        linkReason = required(linkReason, "linkReason");
        if (unlinkedAt == null && (unlinkedBy != null || unlinkReason != null)) {
            throw new IllegalArgumentException("unlink actor/reason require unlinkedAt");
        }
        if (unlinkedAt != null) {
            Objects.requireNonNull(unlinkedBy, "unlinkedBy cannot be null");
            unlinkReason = required(unlinkReason, "unlinkReason");
            if (unlinkedAt.isBefore(linkedAt)) {
                throw new IllegalArgumentException("unlinkedAt cannot precede linkedAt");
            }
        }
    }

    public static VentureReference link(
            String capability, String resourceType, String resourceId,
            UUID actorId, String reason, Instant at) {
        return new VentureReference(UUID.randomUUID(), capability, resourceType, resourceId,
                at, actorId, reason, null, null, null);
    }

    public boolean isActive() {
        return unlinkedAt == null;
    }

    public VentureReference unlink(UUID actorId, String reason, Instant at) {
        if (!isActive()) throw new IllegalStateException("reference is already unlinked");
        Objects.requireNonNull(actorId, "actorId cannot be null");
        Objects.requireNonNull(at, "at cannot be null");
        if (at.isBefore(linkedAt)) throw new IllegalArgumentException("unlink time cannot precede link time");
        return new VentureReference(referenceId, capability, resourceType, resourceId,
                linkedAt, linkedBy, linkReason, at, actorId, reason);
    }

    private static String required(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return normalized;
    }
}
