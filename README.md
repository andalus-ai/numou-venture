# Numou Venture

Industry-neutral business undertaking and venture lifecycle capability for Numou.

Venture represents a durable undertaking across formation, activation, operation, transition, completion, suspension, and dissolution. It provides the canonical identity and lifecycle of the undertaking while composing other capabilities for parties, partnerships, contracts, projects, assets, finance, governance, documents, and operational workspaces.

A Venture is not itself a legal entity, partnership agreement, project plan, accounting ledger, or ERP workspace.

## Ownership

Venture owns its identity, purpose, scope, classification, lifecycle, venture-level structure, relationships to other ventures, and references to authoritative records in sibling capabilities.

Venture does not own canonical identity (Identity/Party), collaboration and participation (Partnership), opportunity or deal negotiation (Opportunity/Deal/CRM), contract execution (Contract), document binaries (Document), project delivery or generic project portfolios (Project), asset lifecycle (Asset), Money/accounting/payment/settlement (Finance), Sharia-specific arrangements and allocations (Syirkah), tenant lifecycle (Numou Core), workspace provisioning (BOS), workflow execution (Workflow), or shared audit/history (History).

Do not introduce a Venture-owned portfolio aggregate until Project and Investment ownership have been audited. The initial M0 audit confirms that Project already owns generic project portfolio management.

## Principles

1. A venture may be informal or formal, temporary or long-lived, single-party or multi-party, and may or may not have a separate legal entity.
2. Venture is neutral by default. Industry, jurisdictional, regulatory, religious, and commercial policy profiles are optional and versioned.
3. A person or organization may participate in many ventures simultaneously and in different capacities. Participation authority belongs to the relevant relationship and authorization capabilities.
4. One venture may reference multiple partnerships, contracts, projects, workspaces, and asset relationships over time.
5. Venture lifecycle is distinct from contract, partnership, project, financial closing, and workspace lifecycles.
6. Completed or dissolved ventures remain historically addressable subject to retention, privacy, and legal-hold policies.
7. Cross-capability operations use public contracts, stable identifiers, tenant/actor context, idempotency, and durable events.

## Architecture

Venture follows ports-and-adapters (hexagonal) architecture. See [Hexagonal Architecture](docs/architecture/HEXAGONAL-ARCHITECTURE.md) for dependency rules and current implementation gaps. The existing domain is framework-independent; application use cases and outbound ports currently share one package. Concrete inbound/outbound adapters and composition wiring are not yet implemented. Read [AGENTS.md](AGENTS.md), the [M0 source and consumer audit](docs/architecture/M0-SOURCE-AND-CONSUMER-AUDIT.md), and the ownership, domain model, lifecycle, and roadmap documents before implementation.

## Status

This repository has an architecture baseline and an initial, partial M0 source/consumer audit. The audit confirms the key Project, Partnership, Development, Finance Syirkah, Construction, BOSS and Core ownership boundaries. It also records that the Deal repository is currently empty, so no Deal integration contract may be assumed. The original monorepo source inventory, full sibling consumer search and several platform contracts remain outstanding.

## Initial implementation

The repository now contains a dependency-light Java 21 Maven domain artifact (`numou-venture-domain`). It implements:
- typed Venture identity and descriptive profile;
- append-only profile revisions;
- versioned, policy-driven lifecycle transitions with actor/reason provenance;
- optimistic aggregate revision checks;
- append-only links to externally owned capability records, including explicit unlink history.

The first increment intentionally has no Quarkus, persistence, HTTP, broker, or sibling artifact dependency. Tenant and actor identifiers are represented as UUIDs at this isolated domain boundary until canonical Foundation and trusted-actor contracts can be consumed through verified published artifacts. Application adapters must bind authenticated tenant/actor context before invoking this domain.

Persistence, transactional outbox, idempotent command handling, authorization, API/event transport and production integrations are not implemented or claimed. The full M0 source/consumer audit remains open.


## Application boundary (M2 in progress)

The application package now defines command context, fail-closed authorization, tenant-scoped repository, unit-of-work, idempotency, and outbox ports. The command service covers registration, profile revision, lifecycle transition, external-reference link/unlink, and retrieval.

The application contract deliberately does not select a database, broker, HTTP framework, or Foundation artifact. A production adapter must enforce tenant predicates on every repository operation and commit aggregate writes, idempotency receipts, and outbox records atomically. Same tenant/key/fingerprint replays the original result; reuse of a key with a different fingerprint must fail. The included in-memory test fixture is contract-test evidence only, not a production adapter.

For now, domain and application packages share the lightweight Maven artifact to avoid a disruptive module move while M0 dependency/publication contracts remain unverified. Keep the package boundary explicit; split into separate artifacts when the verified Numou build conventions and dependency graph are available.
