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

Venture uses the established Numou Maven reactor convention with separate `numou-venture-domain` and `numou-venture-application` artifacts. Application code is split into `application.port.in`, `application.port.out`, and `application.service`. The root reactor inherits the shared `numou-parent`. See [Hexagonal Architecture](docs/architecture/HEXAGONAL-ARCHITECTURE.md) for the dependency rules and adapter implementation gates. Read [AGENTS.md](AGENTS.md), the [M0 source and consumer audit](docs/architecture/M0-SOURCE-AND-CONSUMER-AUDIT.md), and the ownership, domain model, lifecycle, and roadmap documents before implementation.

## Status

This repository has an architecture baseline and an initial, partial M0 source/consumer audit. The audit confirms the key Project, Partnership, Development, Finance Syirkah, Construction, BOSS and Core ownership boundaries. The initial audit recorded an empty Deal repository; a later follow-up found a new domain/application skeleton, but no accepted Deal-to-Venture formation contract has been verified. The original monorepo source inventory, full sibling consumer search and several platform contracts remain outstanding.

## Initial implementation

The repository contains a Java 21 Maven reactor with a framework-neutral `numou-venture-domain` module and a separate `numou-venture-application` module. The domain module implements:
- typed Venture identity and descriptive profile;
- append-only profile revisions;
- versioned, policy-driven lifecycle transitions with actor/reason provenance;
- optimistic aggregate revision checks;
- append-only links to externally owned capability records, including explicit unlink history.

The first increment intentionally has no Quarkus, persistence, HTTP, broker, or sibling artifact dependency. Tenant and actor identifiers are represented as UUIDs at this isolated domain boundary until canonical Foundation and trusted-actor contracts can be consumed through verified published artifacts. Application adapters must bind authenticated tenant/actor context before invoking this domain.

The application module now defines idempotent command, authorization, repository, unit-of-work, and outbox contracts. Their in-memory tests do not establish production persistence, transactional outbox, or durable idempotency guarantees. The full M0 source/consumer audit remains open.


## Application boundary (M2)

The application module exposes driving ports `VentureCommands` and `VentureQueries`, implemented by `VentureApplicationService` in `application.service`. Driven ports in `application.port.out` define tenant-scoped persistence, transaction/unit-of-work, idempotency, authorization, and outbox contracts. Use-case tests exercise these ports with in-memory fakes; they do not prove production database or outbox durability. The command surface includes generic source-based formation: it pins an external source revision, records immutable acceptance provenance, and requires tenant-scoped atomic source deduplication. It deliberately does not depend on Deal or fetch source records.

The module intentionally has no concrete persistence, broker, HTTP, or identity adapter yet. Such adapters must be separate modules and depend inward on application/domain contracts. They will be added only after M0 verifies the canonical Foundation context, transaction/outbox envelope, persistence and migration conventions, and actual consumers. The CI workflow installs the shared Numou Maven parent from the Core repository and verifies the full reactor.
