# Venture Lifecycle and Formation

**Status:** Initial lifecycle baseline; transitions and policy hooks require review before implementation.

## Lifecycle ownership

Venture owns the authoritative lifecycle state and invariants of the undertaking. Workflow may orchestrate tasks, reminders, and approvals but does not own Venture state. Deal, Contract, Partnership, Finance, Business Closing, Syirkah, Project, and BOS retain their own lifecycles.

## Candidate states and transitions

| State | Meaning |
|---|---|
| PROPOSED | Venture intent recorded |
| FORMING | Formation in progress |
| READY | Declared activation prerequisites satisfied |
| ACTIVE | Venture is operating |
| SUSPENDED | Operations paused by authorized decision |
| COMPLETING | Undertaking is winding down |
| COMPLETED | Intended undertaking completed |
| DISSOLVED | Formally ended under applicable process |
| CANCELLED | Formation abandoned before activation |

Candidate transitions:
- PROPOSED → FORMING or CANCELLED
- FORMING → READY, ACTIVE where policy allows, or CANCELLED
- READY → ACTIVE, FORMING, or CANCELLED
- ACTIVE → SUSPENDED or COMPLETING
- SUSPENDED → ACTIVE or COMPLETING
- COMPLETING → COMPLETED or DISSOLVED
- COMPLETED → DISSOLVED only where a distinct formal dissolution step is meaningful

These are candidate transitions, not a fixed universal workflow. Corrections require an explicit authorized compensating decision with provenance. Completed or dissolved ventures are not physically deleted.

## Formation and activation

Formation may originate from a finalized Deal handoff, direct organization registration, partnership/consortium initiative, acquisition, spin-off, joint venture, or migration from an external system.

A handoff identifies source capability and record, accepted source revision, idempotency key, tenant, initiating actor, intended venture metadata, and relevant agreement/partnership/party references. It does not copy the source aggregate.

Activation criteria are policy-driven and may include accountable initiating party, governance decision, executed agreement, operational plan/project, resource readiness, optional BOS workspace provisioning, regulatory/professional approvals, or Sharia review where explicitly selected. No checklist is universally mandatory. Record the policy version and decision authority.

## Completion, dissolution, and history

Before completion/dissolution, consumers may need to reconcile outstanding contracts, partner exit and settlement, financial/tax closing, asset custody/disposition, workforce transitions, project handover, customer/supplier commitments, disputes, and evidence retention.

Venture records lifecycle decisions and references to outcomes; it does not execute sibling-domain processes.

Archive/hide from active views is distinct from deletion/anonymization. Retention must account for privacy, legal obligations, dispute holds, and shared records.

## Candidate events

VentureRegistered, VentureProfileRevised, VentureFormationStarted, VentureReadinessConfirmed, VentureActivated, VentureSuspended, VentureReactivated, VentureCompletionStarted, VentureCompleted, VentureDissolved, VentureCancelled, VentureReferenceLinked, VentureReferenceUnlinked.

Align event envelope and schema versioning with Numou Foundation before implementation. Events should include event ID, tenant, aggregate ID/revision, occurred-at, actor, correlation/causation, and source metadata.


## Implemented transition behavior

The initial `StandardVentureLifecyclePolicy` implements the candidate transition graph in this document and is versioned as `venture-lifecycle/1`. Every accepted transition records the aggregate revision, source/target states, actor UUID, reason, policy version and decision time. Commands must provide the expected aggregate revision; stale writes fail explicitly.

The implementation records descriptive profile revisions and capability-reference link/unlink history. It does not yet implement readiness evidence, sibling-process reconciliation, workflow orchestration, authorization, or distributed event delivery. Those remain application/integration concerns for later milestones.
