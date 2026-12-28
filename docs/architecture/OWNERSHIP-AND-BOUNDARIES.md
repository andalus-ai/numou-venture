# Venture — Ownership and Domain Boundaries

**Status:** Initial architecture baseline; source and consumer audit required before implementation.

## Purpose

Venture owns the canonical business-undertaking concept and its lifecycle. It represents a commercial, professional, social-enterprise, investment, or other undertaking without assuming that the undertaking is itself a legal entity or a specific contractual form. A venture may be short-lived or permanent and may exist before formal agreements are complete.

## Ownership

Venture owns:
- stable Venture identity and tenant-scoped lifecycle;
- name, purpose, scope, description, classification, declared operating intent, and effective dates;
- venture-level structure and links between parent/child, related, successor, or predecessor undertakings;
- versioned references to participating parties/organizations, partnerships, contracts, projects, assets, and BOS workspaces;
- lifecycle decisions, effective dates, completion, suspension, reactivation, transition, and dissolution records;
- venture portfolio membership only where no existing portfolio capability owns it;
- durable venture metadata and provenance references.

## Explicit non-ownership

| Concern | Owner | Venture interaction |
|---|---|---|
| Person, organization, legal entity, party identity | Identity / Party | Stable references |
| Tenant and tenant membership | Numou Core / Tenancy | Trusted tenant context |
| Partnership relationship, participation, roles, qualification | Partnership | Partnership references |
| Opportunity publishing and applications | Opportunity / CRM / Marketplace | Formation source reference |
| Deal room, negotiation, due diligence | Deal | Finalized formation handoff |
| Contract lifecycle, obligations, signatures | Contract | Contract references |
| Document identity, versions, storage | Document | Evidence references |
| Project, WBS, tasks, milestones, scheduling | Project | Project associations |
| Asset identity, custody, valuation and lifecycle | Asset | Asset references |
| Money, accounting, capital balances, payment, billing, settlement | Finance | Published financial facts only |
| Sharia-specific arrangements and profit/loss allocation | Syirkah | Syirkah references |
| Workforce and employment | Workforce | Workforce references |
| Workspace, module provisioning and entitlements | BOS / platform composition | Provisioning request/result |
| Workflow execution | Workflow | Declare required transitions |
| Shared audit/history | History / Audit | Domain events and provenance |
| Analytics/read models | Analytic / consumer projections | Publish facts/events |

## Adjacent concepts

- **Venture vs Organization:** an organization is a canonical party/legal or operational identity. A venture is an undertaking that may be operated by one or more organizations or parties before a separate legal entity exists.
- **Venture vs Partnership:** a partnership is a collaboration relationship; a venture is the undertaking being pursued. One venture can have multiple partnerships, and one partnership can participate in multiple ventures.
- **Venture vs Deal:** Deal owns negotiation and due diligence. Venture owns the resulting undertaking and its lifecycle.
- **Venture vs Contract:** a venture may be governed by multiple contracts and continue after one contract expires or is replaced.
- **Venture vs Project:** Venture is the business undertaking; Project is a bounded delivery effort. A venture may sponsor multiple projects.
- **Venture vs Syirkah:** Syirkah is a Sharia-specific contractual/economic arrangement. Not every venture is a Syirkah.
- **Venture vs BOS workspace:** a workspace is a software environment. A venture may have multiple workspaces over time or operate without one.
- **Venture vs portfolio:** portfolio is a grouping/view of multiple ventures; it does not change member venture identity or legal status.

## Invariants

1. Venture IDs are stable, tenant-scoped, and never reused.
2. A venture has a declared purpose and accountable initiating actor/party reference, but need not have a legal entity or formal partnership at creation.
3. External references do not transfer ownership of the referenced records.
4. Venture does not infer authority from a profile or global role; authorization comes from trusted contextual policy and relevant relationship contracts.
5. Lifecycle transitions record actor, authority/policy reference, effective time, reason, correlation, and expected aggregate revision.
6. Completed/dissolved ventures remain historically addressable. Archival/visibility and deletion are separate and subject to retention, privacy, legal-hold, and shared-record constraints.
7. A venture cannot be marked operational merely because a BOS workspace was provisioned.
8. Venture completion does not imply financial closing; Finance/Business Closing own financial closure and Syirkah owns contractual allocation/settlement.
9. Venture status never implies profitability, investment suitability, solvency, legal validity, regulatory compliance, or Sharia certification.

## Integration patterns to validate

- Deal → Venture: idempotent formation handoff with source deal ID, accepted proposal revision, intended participant/partnership references, tenant, actor, and idempotency key.
- Partnership and Contract → Venture: references and material lifecycle events, not shared aggregates.
- BOS → Venture: workspace provisioning result and references.
- Project → Venture: project association and delivery status projection.
- Finance / Business Closing → Venture: closing references and high-level published status only.
- History / Analytics → Venture: versioned events and rebuildable projections.

All commands must be tenant-scoped, authorized, idempotent, concurrency-safe, and auditable. Cross-capability workflows define retry, compensation, and reconciliation behavior.

## Open decisions

1. Audit Core/Foundation for venture-like aggregates and identifiers.
2. Audit CRM, Marketplace, Development, Partnership, Project, and Finance for existing venture concepts and consumers.
3. Determine portfolio ownership after auditing Project and Investment capabilities.
4. Decide whether Venture needs a minimal non-authoritative participant association or only external references.
5. Align event envelope, tenant/actor context, error codes, and Maven conventions with current Foundation contracts.
