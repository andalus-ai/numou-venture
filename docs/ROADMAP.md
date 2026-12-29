# Numou Venture Roadmap

**Status:** Architecture baseline; milestones are proposals pending source inventory and contract alignment.

## M0 — Source and consumer audit

- [x] Inspect Project, Partnership, Finance Syirkah, Construction and Numou capability ownership documents.
- [x] Inspect representative Project aggregate and legacy Project financial-shaped types.
- [x] Record initial source-to-owner dispositions and explicit no-move/no-delete safeguards.
- [x] Review the recorded Core M0 live-tree/POM inventory and current capability ownership matrix.
- [x] Retrieve a fresh recursive tree for the current `numu/core` subtree and inspect selected Ecosystem, Foundation, Identity contract and Reliability source packages.
- [ ] Reconcile the full monorepo (`common/`, developer-platform, scripts), all candidate migrations, APIs/events, tests, consumers and deployments.
- [x] Inspect Development and BOSS ownership boundaries. The initial Deal repository was empty; a later follow-up found a domain/application skeleton, but no Venture handoff contract is verified.
- [x] Inspect Identity, Asset, History and Document ownership/build contracts at repository overview/POM/architecture level; exact Identity reference source and concrete adapter behavior remain open.\n- [ ] Locate and inspect authoritative Contract and Workflow public contracts.
- [ ] Inspect the general Opportunity/Social discovery contract separately from DevelopmentOpportunity; verify Core social-graph ownership and avoid treating adapters as domain owners.
- [ ] Complete consumer/deployment inventory and verify published parent/BOM/dependency contracts.
- Acceptance: complete ownership and migration inventory reviewed before cross-capability, persistence, or transport implementation. Evidence: [M0 Source and Consumer Audit](architecture/M0-SOURCE-AND-CONSUMER-AUDIT.md) and [M0 Legacy Source Inventory](architecture/M0-LEGACY-SOURCE-INVENTORY.md). M0 remains open. The user-authorized M1 implementation is limited to the isolated, framework-neutral Venture domain; integrations and infrastructure remain gated on M0 contract verification.

## M1 — Domain foundation

- [x] Define typed VentureId and tenant-scoped aggregate boundary.
- [x] Implement registration, profile revision, and lifecycle transitions.
- [x] Add versioned transition policy, actor/reason provenance, revision checks, and monotonic operation-time checks.
- [x] Add append-only capability references with explicit unlink history.
- [x] Add focused JUnit domain tests for registration, profile history, transitions, stale revisions, terminal states and reference history.
- [ ] Run Maven tests in CI/local environment; this execution environment could not reach GitHub to obtain a checkout, so build/test execution is not yet verified.
- [ ] Replace UUID tenant/actor boundary values with canonical Foundation context through a verified dependency/adapter contract.
- Acceptance: framework-neutral domain module builds and tests independently; tenant/actor binding is enforced by application adapters.

## M2 — Application contracts

- Define trusted actor/tenant context and authorization ports.
- [x] Define register, revise, transition, link-reference, and source-based formation-handoff use cases.
- [ ] Bind source-based formation to the reviewed Deal contract; the generic source contract deliberately does not depend on Deal.
- Define idempotency, repository, unit-of-work, and outbox ports aligned with Foundation.
- Acceptance: tests prove authorization, idempotency, concurrency, and atomic state/outbox behavior.

## M3 — Formation and sibling integration

- Integrate Deal formation handoff.
- Add references to Partnership and Contract.
- Add optional BOS workspace provisioning and Project associations.
- Define retries, reconciliation, and compensation.
- Acceptance: duplicate handoffs do not create duplicate ventures; downstream provisioning failure does not corrupt Venture lifecycle.

## M4 — Persistence and transport adapters

- Add persistence only after confirming supported storage conventions and migration ownership.
- Add transport APIs/events only for real consumers and approved versioning.
- Acceptance: tenant-scoped integration tests, migration tests, and public-contract compatibility checks pass.

## M5 — Portfolio and advanced relationships

- Audit existing portfolio owners before implementing portfolio behavior.
- Add parent/child, successor/predecessor, spin-off, joint initiative, and strategic relationships where required.
- Add rebuildable query projections without taking ownership of analytics or investment portfolio state.
- Acceptance: cycle prevention, authorization, revision, and history tests pass.

## M6 — Operational maturity

- Add observability, runbooks, retention, and export behavior.
- Verify embedded, modular-monolith, and remote composition modes actually supported.
- Acceptance: support matrix and CI evidence accurately describe tested capabilities.

## Non-goals for initial release

No ERP/workspace provisioning engine, deal room, opportunity marketplace, legal contract engine, partnership role/qualification engine, accounting/Money/capital ledger, profit/loss calculation, settlement, project scheduling, or Sharia rules embedded in neutral Venture domain.


### M0 source-level findings added (2026-12-29)

- [x] Inspect live Ecosystem Party, Organization, Participant and relationship source models and selected registration/lookup ports.
- [x] Inspect Foundation TenantId, ExecutionContext, DomainEvent, AggregateRoot, UnitOfWork, EventPublisher and TenantContext source contracts.
- [ ] Resolve the parallel Party/Organization versus legacy Participant model surface with Core/Ecosystem owners; verify identity/participant reference semantics and any migration/crosswalk.
- [ ] Verify concrete Ecosystem transaction/outbox implementation, persistence mappings/migrations and event consumers.
- [ ] Inspect Partnership source contracts for relationship mapping; inspect Identity, Contract, Asset, History and Workflow public contracts.
- [ ] Verify idempotency/inbox/outbox conventions and clean external consumption of Foundation artifacts.\n- [x] Verify the source shape and semantics of Identity `CanonicalSubjectReference`.
- [ ] Verify clean external consumption of Identity/Asset/Foundation/Reliability artifacts; inspect concrete History/Asset transaction and migration implementations.

**Decision:** Keep Venture documentation-only. Use Foundation TenantId/ExecutionContext as application-boundary candidates, but do not add dependencies or implement event delivery until publication and concrete transaction/outbox contracts are verified. Party/Organization identity and Ecosystem Participant are distinct references; Venture owns neither. Ecosystem ParticipantRelationship is not a substitute for Partnership.


### Partnership and Ecosystem persistence follow-up (2026-12-29)

- [x] Inspect Partnership aggregate, PartyRef-based participants, contextual roles, lifecycle and collaboration-arrangement terms source.
- [x] Inspect Partnership idempotency/outbox/authorization/trusted-actor application ports as design evidence (not as Venture dependencies).
- [x] Inspect selected Ecosystem JDBC adapters confirming global Party identity versus tenant-scoped Party↔Participant associations.
- [ ] Verify full Ecosystem/Partnership schema migrations, Participant persistence, transaction composition and event consumers.
- [ ] Resolve the older Ecosystem Participant aggregate and canonical Party/Organization model overlap with Core owners.

**Integration decision:** Venture references Party/Organization identity and Partnership collaboration; it may optionally reference an Ecosystem Participant only for ecosystem-facing participation. It owns none of those aggregates. No automatic mapping between Ecosystem ParticipantRelationship and Partnership is allowed without a versioned adapter contract.


### M2 application contracts — implementation increment (2026-12-29)

- [x] Add trusted command context (tenant, actor, correlation) as an adapter-supplied boundary value.
- [x] Define explicit authorization actions and fail-closed access-policy port.
- [x] Define tenant-scoped repository port with optimistic expected-revision save contract.
- [x] Define transaction-scoped unit-of-work, idempotency and outbox ports.
- [x] Add command service for register, profile revision, lifecycle transition, reference link/unlink and read.
- [x] Emit capability-owned event payloads for successful state changes; transport envelope/schema policy remains adapter-owned and unverified.
- [x] Add application contract tests for registration/outbox, idempotent replay, fingerprint conflict and authorization denial.\n- [x] Extend tests for tenant-scoped idempotency, rollback in the transactional test fixture, optimistic mutation, lifecycle/reference events, and read authorization (PR #2; Java CI passed).
- [ ] Verify production adapter transaction rollback, durable outbox and idempotency receipts.
- [ ] Verify canonical Foundation TenantId/ExecutionContext and actor authorization integration.
- [ ] Split domain/application into separate published artifacts after M0 verifies repository build/publication conventions.
- Acceptance: application use cases depend only on Venture domain and declared ports; production durability and integration are not claimed by these in-memory contract tests.


### M0 cross-capability contract follow-up (2026-12-29)

- [x] Locate and inspect `numou-identity-contract` source (`CanonicalSubjectReference`); clean external publication/resolution remains unverified.
- [x] Review Asset reactor/module boundaries and declared domain/SPI layering; public reference and persistence contracts remain unverified.
- [x] Review History historical-knowledge versus operational-event boundary and declared PostgreSQL/outbox architecture.
- [x] Review Document ownership contract for immutable document versions, storage separation, tenant authorization and outbox delivery.
- [ ] Locate authoritative Contract and Workflow repositories/modules; no dedicated `numou-contract` or `numou-workflow` repository was found in this organization search.
- [ ] Inspect concrete Asset/History migrations and transaction/outbox implementations, then verify Identity/Asset/Foundation artifacts with clean external consumer builds.

**Decision:** No new Venture integration dependency or adapter is introduced. Identity, Asset, Document, History, Contract and Workflow remain externally owned. M0 stays open until source-level public contracts, persistence/transaction behavior, consumers and artifact publication are verified.


### Initial documentation-only hexagonal attempt (superseded)

The first attempt added only architecture documentation and empty package markers. That was not sufficient and has been replaced by the real Maven reactor and package refactor tracked below. No empty adapter/bootstrap module is retained.


### Maven reactor and hexagonal implementation (2026-12-29)

- [x] Align root build with the shared Numou `numou-parent` and reactor packaging.
- [x] Split `numou-venture-domain` and `numou-venture-application` into separate Maven modules, following the BOSS/Syirkah module convention.
- [x] Move aggregates and domain tests into the domain module.
- [x] Split application driving ports (`VentureCommands`, `VentureQueries`), driven ports (`application.port.out`), and service implementation (`application.service`).
- [x] Add ArchUnit tests for domain/application dependency direction and inbound-port isolation.
- [x] Add CI that checks out Numou Core, installs the shared parent, and verifies the full Venture Maven reactor.
- [x] Confirm CI passes and correct any reactor/import/test failures (Java 21 Maven reactor and ArchUnit tests passed in GitHub Actions run 52467644938).
- [ ] Add a concrete adapter module only after M0 verifies Foundation, persistence, migration, transaction/outbox and consumer contracts.

**Decision:** Follow the actual Numou module convention demonstrated by `numou-bos` and `numou-syirkah`, and the explicit application port layout demonstrated by `numou-deal`. No empty adapter/bootstrap module is added. Domain and application are real Maven artifacts; adapter modules will represent real implementations when justified.


### Source-based formation handoff (2026-12-29)

- [x] Add a capability-neutral source identity containing source capability, resource type, resource ID, and accepted source revision.
- [x] Persist immutable formation provenance on Venture: accepted source revision, accepting actor, reason, and acceptance time.
- [x] Add an application command with a separate authorization action.
- [x] Define tenant-scoped source lookup and an atomic insert-if-absent repository contract so retries with different command keys cannot create duplicate Ventures.
- [x] Emit a formation event carrying the pinned source provenance.
- [x] Add domain and application tests for source revision validation, provenance preservation, duplicate delivery, and changed-source-revision rejection.

**Boundary:** This is a generic handoff contract, not a Deal adapter. It does not fetch or trust a source record itself. A caller must first authorize and validate the source decision, then pass its immutable identity and revision. The production repository must implement the uniqueness guarantee atomically; the in-memory test fixture is behavioral evidence only. Deal integration remains gated on a reviewed Deal public contract and consumer contract.


### Fresh Core source audit (2026-12-29)

- [x] Inspect the actual Identity `CanonicalSubjectReference` type and distinguish it from Ecosystem `IdentitySubjectRef`.
- [x] Confirm Foundation `ActorId` is string-valued and that Venture's UUID actor mapping is not lossless for system/service actors.
- [x] Inspect Ecosystem Party, Organization, Participant and Party↔Participant association source/migration.
- [x] Inspect the Reliability EventEnvelope/OutboxEntry and caller-owned JDBC append-port contract.
- [ ] Verify concrete Reliability producer adapter wiring and clean external dependency consumption.
- [ ] Resolve Party/Participant migration/crosswalk and the missing Participant foreign-key question with Core/Ecosystem owners.
- [ ] Complete the full monorepo, migration, consumer and deployment inventory.

