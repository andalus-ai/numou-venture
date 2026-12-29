# M0 — Legacy Numou source inventory and evidence gaps

**Date:** 2026-12-29  
**Status:** Partial inventory from current architecture records; direct source-tree and consumer verification remains open.

## 1. Scope

This document follows the initial Venture source/consumer audit. It records what can be established from the current Numou Core architecture inventory and capability matrix, and separates that evidence from unverified assumptions.

No source code, POM, database schema, migration, event, API or consumer has been moved, deleted or modified by this inventory.

## 2. Core repository evidence

The current Core README confirms that `andalus-ai/numu` contains multiple Maven reactor roots and no single repository-root build entry point. Its Core Module Inventory reports a recursive tree snapshot of 2,445 entries and 77 POM files, with top-level `.github/`, `common/`, `core/`, `docs/`, `scripts/`, `tests/` and `tools/`; it reports no repository-root `pom.xml`.

That inventory distinguishes:
- `core/`: platform Maven aggregator and technical platform modules;
- `common/`: separate Maven hierarchy;
- `core/tenancy/`: canonical Core tenancy source;
- `core/application-platform/`: separate optional platform-capability reactor;
- `common/analytics` and `common/numou-communication`: source retained because destination acceptance and consumers are not verified.

The inventory explicitly warns that an absent source directory does not prove migration acceptance, publication or consumer migration. Its tree snapshot is dated 2026-11-30 and later December reconciliation sections are appended. Treat its paths as recorded evidence requiring a fresh live-tree check before any source movement.

## 3. Venture-like source findings

The inspected Core Module Inventory and current Domain Capability Matrix do not identify an accepted legacy `venture` source root or a Venture aggregate as a migrated Core capability.

The Domain Capability Matrix's historical 2026-11-12 source-root mapping lists `project/` among deferred roots, while the later 2026-11-30 live Core tree summary lists only `common/` and `core/` as top-level source roots. The two snapshots are not equivalent and must not be combined into a claim that a current Project source root exists or that Project migration is complete.

No direct source-code search result was returned for the following terms in `andalus-ai/numu`: `venture`, `business lifecycle`, `business profile`, `enterprise`, `organization`, `portfolio`, `business registration`, `ventureId`, and `BusinessAggregate`. The GitHub code-search integration returned no indexed results in this session. This is an evidence limitation, not proof that no matching source exists.

Accordingly, there is currently no evidence-based legacy Venture class/table/event/API to migrate. M0 must not invent one or create compatibility aliases for hypothetical legacy types.

## 4. Adjacent Core ownership risks

The Core Module Inventory classifies `core/ecosystem` provisionally as an Ecosystem capability and asks for overlap review with Identity, Commerce and marketplace ownership. The historical Domain Capability Matrix also mentions a social-graph domain under the former `core/framework/` source mapping, but that mapping predates the live-tree correction and is not proof of its current package location or owner.

Before implementing any Venture-level participant, social graph, organization or relationship projection:
- verify canonical Party/Organization IDs and public reference contracts from Identity/Ecosystem;
- verify whether a social graph contract is still Core-owned, extracted, or merely an adapter;
- do not interpret a security `social-graph-adapter` as ownership of the social graph domain;
- keep participant roles and collaboration arrangements in Partnership;
- keep canonical identity and membership authority outside Venture.

The Core inventory assigns `core/workflow` to generic platform orchestration only; Venture must not introduce a second workflow engine or take ownership of capability-specific processes.


## 4.1 Direct POM inspection: Ecosystem, Social Graph and Foundation

The current `core/pom.xml` explicitly aggregates `core/ecosystem/` and `core/foundation/`. The Ecosystem domain POM describes the following domain concepts: `Participant`, `Capability`, `ProviderCapability`, `ParticipantRelationship` and `EcosystemContract`. Its application POM describes use cases for registering participants, publishing capabilities, declaring provider capabilities, establishing participant relationships and recording ecosystem contracts.

This is a concrete overlap risk that must be resolved before Venture or Partnership introduces another participant/relationship registry. Do not assume Ecosystem Participant is the same thing as canonical Identity Party, Partnership, or Venture. The POM descriptions establish declared vocabulary and module dependencies, not the exact invariants or production behavior. Inspect the actual domain source and public APIs before deciding whether Venture stores only typed Party/Organization references and whether Partnership must integrate with Ecosystem.

The Core BOM contains dependency-management entries for `numou-social-graph-domain`, `numou-social-graph-spi`, `numou-social-graph-application` and `numou-social-graph-persistence-jdbc`, and includes a comment saying Social Graph is Core-owned. However, the inspected `core/pom.xml` module list does not include a Social Graph reactor, and direct fetches of plausible `core/social-graph/`, `core/framework/social-graph/` and `common/social-graph/` POM paths returned not found. Therefore the BOM entries do not prove that Social Graph source is present, aggregated, published or consumable. Treat Social Graph as a declared ownership intent with unresolved source/build/publication status, not as a verified dependency. The earlier historical matrix reference to a social-graph-adapter under Security is likewise not evidence of Social Graph domain ownership.

The Core Foundation aggregator POM declares five modules: `numou-foundation-kernel`, `numou-foundation-domain`, `numou-foundation-application`, `numou-foundation-testing` and `numou-foundation-adapter`. The Foundation domain aggregator inherits from `numou-framework:0.1.0-SNAPSHOT`, while the shared parent POM defines `numou-parent:0.1.0-SNAPSHOT` and Quarkus platform version `4.0.2`. The repository's own extraction strategy requires a clean consumer build and publication verification before treating parent, BOM or Foundation coordinates as externally consumable. Venture must not assume these coordinates are available from a package registry simply because they are declared in POMs.

## 5. Capability and migration evidence relevant to Venture

The current capability matrix and catalog establish these target owners:
- Project: generic project and portfolio lifecycle;
- Development: feasibility, development opportunities, development plans, gates and readiness;
- Partnership: collaboration relationships, participation and partnership lifecycle;
- Finance: accounting, Money and Syirkah financial semantics;
- Core: shared Foundation, Tenancy and platform composition;
- Venture: neutral undertaking identity and lifecycle, with implementation/source migration not verified.

The catalog explicitly distinguishes repository existence, architecture, implementation and migration evidence. Do not infer artifact publication or clean external dependency resolution from a repository POM or README.

## 6. Required direct verification before M1

A complete source/consumer audit still requires a fresh recursive Git tree and source inspection of:
1. `andalus-ai/numu` default branch, including `core/`, `common/`, scripts, tests, POMs, migrations, workflows and generated API/event schemas.
2. Any current or archived `project/`, `organization/`, `ecosystem/`, `social-graph`, `planning/` or business-registration source locations, with commit history where relevant.
3. All accessible consumers of candidate classes, artifact coordinates, event names, API paths and database tables.
4. Identity/Ecosystem public contracts for Party, Organization and social relationships.
5. Foundation public types for DomainId/TenantId, actor context, event envelope, idempotency, outbox/inbox, concurrency and error contracts.
6. Project and Investment portfolio ownership, including their current implementation and consumer contracts.
7. CI, publication and clean consumer builds for every dependency Venture proposes to consume.

A recursive Git tree was subsequently retrieved for the current `andalus-ai/numu/core` subtree and selected Ecosystem, Foundation, Identity and Reliability sources were inspected. This supersedes the earlier limitation for that subtree only. The complete monorepo tree, `common/`, developer-platform, all migrations, downstream consumers, deployment references and publication evidence remain open; do not mark the full inventory complete.

## 7. Decision

**M0 remains open.** The current evidence supports the approved neutral Venture boundary and confirms that no legacy Venture source has yet been identified for migration. It does not support starting persistence, transport, or sibling adapters.

The next implementation-safe step is to obtain a fresh Core checkout/tree inventory and inspect the canonical Foundation and Identity/Ecosystem contracts. Until then, keep Venture documentation-only and do not add speculative Maven modules or dependencies.


## 4.2 Live source inspection: Ecosystem model surface

A live GitHub recursive tree read was performed for the Ecosystem Domain and Application source directories. It returned concrete source paths for Party, Organization, Participant, ParticipantRelationship, PartyIdentityAssociation, PartyParticipantAssociation, contact/address records, registration events and command handlers. The key findings are recorded in the Venture [M0 Source and Consumer Audit](M0-SOURCE-AND-CONSUMER-AUDIT.md#72-direct-ecosystem-source-inspection-party-and-participant-are-distinct-concepts-with-an-unresolved-legacy-overlap).

The source distinguishes canonical Party identity from ecosystem Participant identity. Organization is keyed by PartyId. PartyIdentityAssociation links an authenticated subject to Party but does not grant access. PartyParticipantAssociation links Party to Participant with a tenant-scoped business classification and is not an authorization grant. ParticipantRelationship links two Participant IDs and is not the same concept as Partnership collaboration.

The source also exposes unresolved overlap: Participant still stores its own code/name/type and optional raw organization UUID, while Party/Organization have separate registration flows. The inspected handlers register these models independently. No verified migration/crosswalk/deprecation contract was found. This must be resolved with Core/Ecosystem owners before Venture consumes Participant as if it were merely an alias for Party.

## 4.3 Live Foundation source inspection

The live Foundation source tree confirms typed TenantId, ExecutionContext (tenant, actor, correlation/causation and trace context), AggregateRoot/DomainEvent, UnitOfWork, EventPublisher and adapter TenantContext. The DomainEvent contract intentionally excludes tenant/aggregate/correlation metadata, placing those in the integration envelope. UnitOfWork and EventPublisher are ports; their presence does not prove transactional outbox delivery. No standard idempotency receipt, outbox/inbox envelope or Venture authorization contract was verified in the inspected paths. See audit section 7.3 for implications.

The Ecosystem and Foundation source directories were recursively listed through the Git tree API and selected source files were fetched. This closes part of the earlier source-path uncertainty but does not complete the original monorepo, migration, consumer, persistence, or publication inventory.


## 4.4 Partnership and Ecosystem persistence source evidence

The live Partnership source tree confirms a tenant-scoped Partnership aggregate composed of canonical PartyRef participants and contextual PartnershipRole values, with distinct collaboration lifecycle and participant withdrawal. CollaborationArrangement is a Partnership-owned versioned terms aggregate, explicitly not a legal contract, workflow or ledger. Its application layer defines tenant-scoped idempotency, outbox, authorization, unit-of-work and trusted actor ports. These contracts support referencing Partnership from Venture rather than duplicating its participants, roles, arrangements or approvals.

Selected Ecosystem JDBC adapters confirm that canonical Party identity is global/non-tenant-owned and protected by optimistic lifecycle version checks, while PartyParticipantAssociation is tenant-scoped for reads and writes. This demonstrates the intended distinction between global identity and tenant-specific business participation. The full schema/migration, Participant persistence, cross-aggregate validation, and concrete outbox transaction behavior remain unverified.


## 4.5 Current Identity contract and Reliability source verification

The 2026-12-29 follow-up located `numou-identity-contract` and its actual `CanonicalSubjectReference(UUID subjectId, String subjectType)` source. Supported subject types are `person` and `organization`. This is an identity reference only, not an authentication or authorization grant. The same follow-up inspected Foundation's string-valued ActorId and the Reliability EventEnvelope/OutboxEntry/JDBC append port. See Venture's M0 source audit section 9 for the exact source paths and integration implications.

This evidence narrows the remaining work but does not prove artifact publication, clean downstream consumption, full outbox adapter wiring, or complete migration/consumer coverage.
