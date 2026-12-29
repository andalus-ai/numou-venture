# Venture — Domain Model

**Status:** Conceptual baseline; aggregate boundaries require validation against existing source and consumer contracts.

## Vocabulary

- **Venture:** durable business undertaking with identity, purpose, scope, lifecycle, and references to parties and capabilities involved.
- **Venture Reference:** typed, tenant-scoped reference to another capability's authoritative record.
- **Venture Relationship:** versioned relation between ventures, such as parent/child, predecessor/successor, strategic affiliation, spin-off, or joint initiative.
- **Venture Portfolio Membership:** association grouping a venture for portfolio oversight; it does not change ownership or legal identity.
- **Venture Lifecycle Decision:** authorized, revision-pinned decision changing lifecycle state.
- **Formation Handoff:** idempotent request from Deal or another authorized source to create or activate a venture.
- **Venture Snapshot:** immutable revisioned view of venture-owned facts, not a copy of sibling financial or contract records.

## Aggregate candidate

Potential root fields:
- VentureId, TenantId, revision;
- name, purpose, scope, description;
- extensible classification and declared operating intent;
- lifecycleState, effectiveFrom, effectiveTo;
- initiating actor/party reference;
- createdAt and updatedAt;
- typed reference set for source deals, parties, partnerships, contracts, projects, assets, and workspaces;
- venture-to-venture relationship references;
- decision and history provenance references.

The root must not embed mutable external aggregates or financial balances. Avoid an unbounded aggregate that accumulates every operational relationship.

A separate VentureRelationship aggregate is justified only if relationships have independent lifecycle, approval, concurrency, or retention requirements. Otherwise use a small revisioned relationship record.

Do not introduce a Portfolio aggregate until existing portfolio owners are audited.

## Candidate lifecycle states

- PROPOSED: undertaking recorded but not authorized to operate.
- FORMING: formation requirements, agreements, participants, or resources are being assembled.
- READY: declared activation prerequisites have been met.
- ACTIVE: undertaking is authorized/declared to operate.
- SUSPENDED: operations are paused by an authorized decision.
- COMPLETING: undertaking is winding down or completing its intended scope.
- COMPLETED: intended undertaking is complete; history remains.
- DISSOLVED: undertaking is formally ended under its governing process.
- CANCELLED: proposal/formation was abandoned before activation.

This is a candidate lifecycle, not a universal workflow. Policy may disallow states or transitions for a venture class. Financial CLOSED, contract TERMINATED, and venture DISSOLVED are distinct concepts.

## Candidate commands and queries

Commands: RegisterVenture, ReviseVentureProfile, RecordFormationHandoff, LinkVentureReference, UnlinkVentureReference (preserving history), ProposeVentureRelationship, ApproveVentureRelationship, TransitionVentureLifecycle, CompleteVenture, DissolveVenture.

Queries: GetVenture, ListVentures, FindVenturesByReference, GetVentureHistory, ListVentureRelationships, GetVenturePortfolioView (projection or external composition).

Names are illustrative; final contracts must follow Numou application conventions.

## Modeling constraints

- Do not model investor/manager/employee roles as global Venture roles. Partnership, Workforce, Contract, and Security own their respective role/authority semantics.
- Do not store capital commitments, contribution balances, valuations, revenue, expenses, profit, loss, or distributions as Venture-owned financial state.
- Asset owns asset identity, custody, and valuation authority.
- A venture can outlive a deal, partnership, contract, project, legal entity, or workspace.
- A deal may produce multiple ventures; a venture may originate from several deals. Formation references must preserve cardinality and provenance.
- Sharia status is never inferred from a venture label. Applicable review and arrangement are explicit references to Sharia and Syirkah decisions/policies.
- Do not promise investment returns or present forecasts as guaranteed outcomes.


## Implemented M1 domain contract

The initial Java domain artifact is deliberately isolated from framework and sibling dependencies.

- `Venture` is immutable and tenant-scoped, with a typed `VentureId`, aggregate revision, current descriptive profile, profile revision history, lifecycle decision history, and external capability references.
- Every mutation requires an expected aggregate revision. A mismatch raises `OptimisticVentureConflictException`.
- Profile and lifecycle changes preserve actor, reason, effective timestamp, and policy version where applicable.
- Lifecycle transitions are evaluated by a versioned `VentureLifecyclePolicy`; the initial standard graph follows the candidate transitions above.
- External references identify a capability, resource type, and resource ID. Unlinking appends unlink metadata rather than deleting the reference.
- The current aggregate uses UUID tenant/actor values to avoid creating duplicate Foundation identity classes while the published Foundation artifact contract remains unverified. This is a temporary integration boundary, not a second tenant/identity model.
- No external record is loaded, copied, or mutated by Venture.

## Aggregate integrity invariants

The implemented aggregate constructor validates its own persisted-state shape before accepting an instance:

- Aggregate revision equals registration plus every subsequent profile revision, lifecycle decision, reference link, and reference unlink.
- Profile revision numbers are contiguous and ordered from one.
- Lifecycle decision aggregate revisions are strictly increasing and cannot exceed the aggregate revision.
- Current lifecycle status matches the latest recorded lifecycle decision (or PROPOSED when no transition has occurred).
- Profile, lifecycle, and reference audit timestamps fall within the aggregate's creation/update interval.
- Unlinking contributes a separate aggregate revision while retaining the original reference record.

These checks are domain invariants, not a persistence/reconstitution API. A durable adapter must still load all required history consistently and use optimistic concurrency when saving.
