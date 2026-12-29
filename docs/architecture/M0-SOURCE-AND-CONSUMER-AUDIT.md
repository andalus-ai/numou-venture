# M0 — Venture source and consumer audit

**Date:** 2026-12-28  
**Status:** Initial repository-level audit; partial source inspection. No source migration or implementation change is authorized by this document.

## 1. Purpose and evidence standard

This audit identifies existing capability owners and concrete overlap risks before adding Venture implementation. It is based on the current default-branch files inspected in the repositories listed below. A repository README or architecture proposal is not treated as proof that every contract is implemented or published.

The GitHub code-search index was unavailable for the inspected Numou repositories, so this is not yet an exhaustive symbol/consumer search. The original Numou monorepo source tree, all migrations, event consumers, API clients, deployment manifests and external consumers still require a dedicated inventory.

## 2. Repositories and source material inspected

| Repository | Material inspected | Finding relevant to Venture |
|---|---|---|
| `numou-project` | README, root POM, Project Extension SPI, M03 Project/Construction ownership audit, Project aggregate, ProjectId, ProjectCostEntry, ProjectProfitability | Project owns generic project lifecycle and portfolio; Project has its own lifecycle and some legacy commercial/financial-shaped models requiring separate ownership work. |
| `numou-partnership` | README, AGENTS, ownership/boundaries, root POM and partnership-domain POM | Partnership owns durable multi-party collaboration, participation/roles, qualification and collaboration arrangements. |
| `numou-finance` | README, AGENTS, Finance boundary decisions, Syirkah module POM and Syirkah README | Finance owns Syirkah financial agreement calculations, partner capital/profit movements, closing, distribution, settlement and accounting integration. |
| `numou-construction` | README, AGENTS and root POM | Construction owns specialist construction execution and commercial/technical evidence; Project's extension SPI allows specialist-owned aggregates to remain outside Project. |
| `numu` | AGENTS and Domain Capability Matrix | Core/Foundation and catalog governance remain authoritative; Venture is an approved neutral capability baseline, not evidence of completed migration or production readiness. |
| `numou-venture` | Existing architecture baseline, README, AGENTS and roadmap | Documentation-only baseline at audit start. |

## 3. Concrete findings

### 3.1 Project is not Venture

The inspected `Project` aggregate owns a project number, name, type, customer reference, planned period and project-specific status transitions (`DRAFT`, `PLANNED`, `ACTIVE`, `ON_HOLD`, `COMPLETED`, `CANCELLED`). It is a delivery/execution concept, not a general business-undertaking identity.

The Project README explicitly assigns generic project and portfolio management to Project. The Venture model must therefore not introduce a competing generic portfolio aggregate. A Venture may reference zero or more Projects; a Project may exist independently of a Venture.

The Project M03 audit identifies legacy commercial and financial-shaped models in Project, including `ProjectContract`, `ProjectClaim`, `ProjectAdvance`, `ProjectRetention`, `ProjectCostEntry`, `ProjectRevenueEntry`, `ProjectFinanceService` and `ProjectProfitability`. It records Finance as owner of generic project cost/revenue transaction facts and treats profitability as a Project read model sourced from Finance. These are not Venture migration candidates. Do not copy, re-home or depend on them from Venture.

The inspected `ProjectCostEntry` currently stores local `BigDecimal` and currency-string fields. The M03 audit already flags alignment with canonical Foundation Money/Finance contracts as an outstanding compatibility concern. Venture must not create another money or transaction representation.

### 3.2 Partnership is a related capability, not a Venture submodel

Partnership's current README and contributor guidance assign it durable collaboration relationships, contextual partner participation and roles, qualification, collaboration arrangements and partnership lifecycle. Canonical Party/Organization identity remains elsewhere; Finance owns money and settlement; Contract owns general contract lifecycle where available.

The cardinality is many-to-many at the capability boundary: one Venture can reference multiple Partnerships and one Partnership can participate in multiple Ventures. Venture must not embed Partnership aggregates, partner roles, qualification evidence or collaboration terms. Use stable public IDs and versioned contracts/events only.

### 3.3 Syirkah is a Finance-owned specialist financial capability

The Finance repository explicitly includes Syirkah finance in its ownership. Its Syirkah README describes a dedicated module containing a Syirkah aggregate and versioned akad, profit/loss allocation, append-only partner movements, close snapshots, liquidation, posting plans and accounting integration.

That implementation is materially more specific than Venture's neutral undertaking lifecycle. Venture must not duplicate Syirkah contract validation, nisbah allocation, capital/loss calculations, partner balances, closing snapshots, distributions, liabilities, liquidation or journal posting. A Venture may reference a Syirkah arrangement and its lifecycle/outcomes through an approved contract. Sharia-specific rules remain optional and owned by the appropriate Finance/Sharia capability.

### 3.4 Project extension pattern is a useful integration precedent

Project Extension SPI v1 deliberately keeps specialist aggregates in their owning capabilities. Project stores opaque, tenant-scoped references and does not parse or load specialist aggregates. Removing a link does not delete the specialist resource.

Venture should follow the same principle for links to Project, Partnership, Deal, Contract, Syirkah, BOS workspace and other sibling resources. Do not invent a generic plugin runtime or arbitrary JSON metadata bag as part of Venture.

### 3.5 Development and Deal boundaries need contract-level follow-up

The approved Numou capability matrix distinguishes Development (opportunity-to-delivery-ready development lifecycle) from Project (delivery execution) and Construction (specialist execution). Deal is separately represented in the catalog/product direction as negotiation and due diligence, but its current implementation and source contracts were not inspected in this pass.

For now, Venture should accept a formation handoff only from a verified, versioned source contract. The handoff must identify the accepted source aggregate and revision, tenant, actor/authority, idempotency key and correlation/causation context. Do not implement a Deal adapter or assume source event names until Deal's current contract is inspected.


## 3.6 Development opportunity is not a generic social/opportunity listing

The inspected Development README and AGENTS describe an executable domain slice with tenant-scoped `DevelopmentOpportunity` and `FeasibilityCase` aggregates, immutable feasibility scenarios, evidence references, review opinions, versioned gate definitions/instances and append-only gate decisions. Development owns the lifecycle from opportunity assessment through feasibility and delivery readiness.

This is a specialist development opportunity, not a generic opportunity marketplace or a Venture. Venture should not absorb feasibility, development plans, gate criteria, scenario calculations or evidence decisions. A resulting Venture may reference the approved Development record and accept a revision-pinned handoff where a business undertaking is actually formed.

Do not conflate the proposed `numou-opportunity` capability with Development's existing `DevelopmentOpportunity` aggregate. Their shared word does not establish shared invariants or ownership. The general opportunity/social discovery contract still needs its own source audit.

## 3.7 BOSS and Core platform have separate composition/provisioning responsibilities

The inspected BOSS README and AGENTS define BOSS as business-application composition: suite definitions, customer-facing module selection, business workspace composition and suite lifecycle. Numou Core / Application Platform owns generic application package descriptors, capability compatibility resolution, tenant application installation lifecycle, durable provisioning coordination and operator operations. Tenancy, Identity and Security remain canonical owners of their respective concerns.

Consequently, Venture must not provision tenants, install application packages, resolve capability compatibility, create workspaces as a lifecycle side effect, or own a product suite. A Venture may be associated with zero or more BOSS workspaces. Workspace creation, suite installation, entitlement, actor authorization, resource authorization and Venture activation are separate decisions.

## 3.8 Initial Deal repository snapshot and subsequent follow-up

At the time of the initial M0 inspection, `andalus-ai/numou-deal` returned an empty-repository response for README, AGENTS and root POM, so no Deal-to-Venture handoff contract could be verified. A later 2026-12-29 follow-up inspection found a new `numou-deal-domain` implementation with explicit `application.port.in`, `application.port.out`, and `application.service` packages and a documented hexagonal dependency rule. This supersedes the repository-empty observation, but does not yet establish an accepted Deal formation/handoff contract, event schema or consumer contract for Venture. Do not infer those interfaces from the existence of the Deal domain/application skeleton.

Do not invent a Deal API, dependency coordinate or event name. The Deal-to-Venture formation handoff remains a design target only until Deal has a reviewed public contract and source/consumer inventory. The eventual handoff should pin the accepted source revision and be tenant-scoped, actor-authorized, idempotent and replay-safe.

## 3.9 History is a shared historical knowledge capability, not Venture-owned event storage

The inspected History README describes chronology, event/entity models and relationship/timeline projections, including tenant-aware graph persistence and projection infrastructure. Venture should preserve its own lifecycle decisions and emit approved events, but must not create a competing general-purpose historical graph, timeline engine or shared audit store. Verify the current History contract and the separate Core/History audit ownership before choosing the integration.

## 4. Initial source-to-owner disposition

| Source concept / record | Canonical owner | Venture disposition |
|---|---|---|
| Business undertaking identity, purpose, scope and neutral lifecycle | Venture | Own |
| Person, organization and canonical Party identity | Identity / Ecosystem / Organization as defined by Core matrix | Reference only |
| Multi-party relationship, participation, roles, qualification and collaboration arrangement | Partnership | Reference only |
| Opportunity discovery and negotiation | Opportunity / Deal owners | Reference accepted formation outcome only |
| General contract lifecycle and obligations | Contract | Reference only |
| Generic project lifecycle, portfolio, WBS, tasks and schedule | Project | Reference only |
| Development feasibility, gates and readiness | Development | Reference outcome and handoff only |
| Construction delivery, BOQ, variation, certification and site evidence | Construction | Reference only |
| Money, journals, accounting, billing, payment, settlement | Finance | No financial state ownership |
| Syirkah akad, profit/loss allocation, partner capital, close and liquidation | Finance Syirkah | Optional reference only |
| Generic asset identity/lifecycle | Asset | Reference only |
| Workspace composition, activation and provisioning | BOS | Optional command/reference; never infer Venture activation from workspace existence |
| Shared audit/history and workflow execution | History / Workflow / Core owners | Emit/consume approved contracts; do not duplicate engines |

No source files, database tables, events, APIs, or persisted records were moved or deleted.

## 5. Required follow-up inventory

Before M1 implementation is treated as ready, complete the following:

1. Inspect the original Numou monorepo source tree and identify any legacy business/venture/enterprise/portfolio aggregates, modules, DTOs, APIs, events, migrations and tests.
2. Inspect Deal and Development repositories for formation/readiness contracts, lifecycle states, source revisions and consumers.
3. Inspect BOS for workspace-to-business/venture references, activation/provisioning semantics and tenant lifecycle dependencies.
4. Inspect Contract, Asset, History, Workflow, Foundation and Core public contracts for canonical IDs, tenant/actor context, event envelope, error codes, idempotency and outbox conventions.
5. Search all sibling repositories and deployment/configuration repositories for consumers of candidate legacy venture concepts.
6. Record each candidate source type/table/event/API with current owner, target owner, consumer list, compatibility strategy, data migration, rollback and retirement evidence.
7. Verify published Maven parent/BOM/dependency coordinates and clean external consumer builds before introducing dependencies. Repository existence and POM declarations do not prove artifact publication or resolvability.

## 6. Implementation gates

- Do not add a Venture portfolio aggregate; Project already owns generic portfolio and investment-portfolio ownership also needs review.
- Do not import Project or Partnership implementation packages or persistence entities.
- Do not introduce a second Party, Organization, Money, contract, project, workflow, audit/history or tenant model.
- Keep Deal/Development/BOS integrations optional and behind versioned public contracts.
- Do not claim source migration, API compatibility, database readiness, Maven publication or production readiness until the corresponding evidence exists.

## 7. Legacy Core source inventory status

The follow-up [M0 Legacy Numou Source Inventory](M0-LEGACY-SOURCE-INVENTORY.md) records the Core repository's available tree/POM evidence and the limits of this session's direct source and consumer search. No legacy Venture class, table, event or API has been identified. The code-search index returned no results and a fresh recursive tree/package inventory could not be performed through the available file-fetch interface. This is explicitly incomplete evidence, not proof that no legacy implementation exists.


## 7.1 Additional Core overlap found in direct POM inspection

The follow-up Core inventory found that the aggregated core/ecosystem domain POM explicitly describes Participant, Capability, ProviderCapability, ParticipantRelationship and EcosystemContract. Its application POM describes participant registration and relationship/contract use cases. This requires a source-level ownership reconciliation with Identity and Partnership before Venture creates any participant registry or relationship model.

The Core BOM also declares Social Graph domain/SPI/application/JDBC artifact coordinates and labels Social Graph Core-owned, but the inspected Core reactor does not aggregate a Social Graph module and plausible source POM paths were not found. Treat this as unresolved ownership/build metadata, not a verified dependency. Similarly, Foundation POMs declare internal 0.1.0-SNAPSHOT coordinates; publication and clean external consumer resolution remain unverified.

See [M0 Legacy Numou Source Inventory](M0-LEGACY-SOURCE-INVENTORY.md) for exact POM evidence and limitations.

## 8. Audit conclusion

The neutral Venture boundary remains justified and is sufficiently distinct from Project, Partnership and Finance Syirkah to proceed with contract design. The next safe increment is not a broad domain implementation: it is completing the Deal/Development/BOS/Core contract audit, then defining the minimal Venture aggregate and formation handoff against verified Foundation conventions.


## 7.2 Direct Ecosystem source inspection: Party and Participant are distinct concepts, with an unresolved legacy overlap

The live default-branch source tree was inspected under `core/ecosystem/ecosystem-domain`, `ecosystem-application` and `ecosystem-persistence-jdbc`. The domain tree contains `Party`, `Organization`, `Participant`, `ParticipantRelationship`, Party identity/participant associations, contact/address types, and separate event/identifier types.

The actual source establishes these distinctions:

- `Party` is documented as canonical cross-domain identity for a person or organization. It owns identity kind and lifecycle only; profile, contact and organization-specific attributes are separate.
- `Organization` is a profile aggregate keyed by the same `PartyId`, not a second organization identity. Its source comment says callers must ensure the Party is of kind ORGANIZATION; the domain model does not synchronously validate this through a Party repository contract.
- `PartyIdentityAssociation` links an authenticated external subject to a Party. Its source explicitly says it does not grant roles, tenant membership or authorization.
- `PartyParticipantAssociation` is tenant-scoped and links a Party to an Ecosystem Participant with a business classification role. Its source explicitly distinguishes it from identity linkage and Participant-to-Participant relationships, and says it is not an authorization grant or tenant membership.
- `Participant` is a separate aggregate with its own ID, code, name, type and lifecycle, plus optional organizationId and tenantId. Its source describes it as an ecosystem participation identity, not software; external providers may have no owning tenant.
- `ParticipantRelationship` is a directed relationship between two Participant IDs, with type, status and effective dates. Its source describes it as the reusable ecosystem-level answer to who trades with whom.

This means the earlier simple label “Ecosystem Participant” is insufficient for Venture integration. Party and Organization are identity/profile concepts; Participant is an ecosystem actor/provider record; PartyParticipantAssociation links the two. Venture must not create any of these. For initial Venture design, the preferred candidate is a typed reference to canonical Party/Organization identity where a person or organization is the subject, plus a separate optional reference to an Ecosystem Participant only when the undertaking actually acts as a provider/customer ecosystem participant. This is a design recommendation, not yet a finalized cross-repository contract.

A material source-level inconsistency remains: the older `Participant` aggregate stores code/name and optional raw UUID organizationId, while the newer `Party`/ `Organization` model separately establishes canonical identity and organization profile. The inspected `RegisterParticipantHandler` still creates Participant directly from command code/name/type/organizationId/tenantId. The application tree also exposes separate RegisterParty and RegisterOrganization commands. This appears to be a parallel/overlapping model surface; no migration, deprecation marker, compatibility policy or authoritative crosswalk was verified in the inspected files. Do not assume the older Participant aggregate is already a thin reference to Party.

### Relationship boundary with Partnership

Ecosystem `ParticipantRelationship` is directed and typed between ecosystem Participant IDs. Partnership's approved boundary is durable collaboration, partner participation/roles, qualification and collaboration arrangements. These concepts may overlap in commercial language but are not interchangeable by default. Venture should reference Partnership records for collaboration and must not use an Ecosystem ParticipantRelationship as a substitute for a Partnership. A future Partnership↔Ecosystem adapter requires explicit mapping, ownership and lifecycle semantics; no such public adapter contract has been verified in this audit.

## 7.3 Foundation source contract inspection

The live Foundation source tree confirms the following reusable contracts:

- `TenantId` is a typed UUID domain ID in Foundation Domain.
- `ExecutionContext` carries optional TenantId, ActorId, correlation/causation IDs, trace/span metadata, time, locale, timezone and attributes. `requireTenant()` fails when tenant context is absent.
- `AggregateRoot` exposes pullable `DomainEvent` values. The Foundation DomainEvent interface intentionally contains only eventId, occurredAt and eventType; its source comment says tenantId, aggregateId and correlationId belong to the integration/message metadata layer, not the pure domain event.
- `UnitOfWork` provides reactive transactional execution and aggregate tracking/synchronization hooks. `EventPublisher` is an outbound publishing port. Neither interface alone proves a transactional outbox implementation.
- `TransactionRunner` is a separate synchronous boundary. `AuditMeta` provides createdBy/updatedBy and timestamps, but the inspected base aggregate itself stores timestamps/version and does not automatically bind actor metadata.
- The adapter `TenantContext` reads request-scoped context and rejects attempts to change a tenant already bound by the security filter; it is a Quarkus adapter concern, not a Venture domain dependency.

No dedicated Foundation DomainId policy for Venture, idempotency key/command receipt contract, outbox record/envelope contract, inbox/deduplication contract, or portable authorization policy port was established from the inspected source paths. The Ecosystem participant registration handler saves an aggregate and calls EventPublisher inside UnitOfWork, while the Party registration handler uses EcosystemTransactionRunner and transaction.events(); this is evidence of different orchestration patterns, not proof of a single platform-wide outbox guarantee.

### M1/M2 implications

1. Venture should use Foundation TenantId and ExecutionContext at application boundaries, not copy tenant/actor/correlation primitives.
2. Venture domain events remain framework-neutral. Tenant, actor, aggregate revision, correlation, causation, schema version and idempotency metadata belong in the approved integration envelope once that contract is verified.
3. Do not implement an outbox adapter or claim atomic event delivery until the concrete persistence adapter and transaction participation are inspected and tested.
4. Do not add a Venture dependency on the Foundation snapshot artifacts until parent/BOM publication and a clean external consumer build are verified.
5. Before M1, resolve the Party/Organization versus legacy Participant overlap with Core/Ecosystem owners and verify PartyId/ParticipantId stability and cross-tenant reference authorization semantics.

## 7.4 Current audit disposition

The Ecosystem and Foundation source-level inspection is now partially complete, but M0 remains open. The remaining gaps include full persistence/migration and event-consumer inspection, Identity ownership reconciliation, Partnership source-level adapter review, Contract/Asset/History/Workflow contracts, original monorepo and all-consumer inventory, and published dependency/clean-consumer verification. No Venture implementation was added.


## 7.5 Partnership source-level confirmation and Ecosystem persistence boundary

The Partnership Domain and Application source trees were recursively inspected. The actual `Partnership` aggregate is tenant-scoped and contains a purpose, scope, lifecycle/revision and a list of `PartnershipParticipant` records. Each participant is a canonical Ecosystem `PartyRef` plus a contextual `PartnershipRole`, joined time and active/withdrawn status. Active Partnership requires at least two distinct active Parties. Withdrawal of a participant is distinct from withdrawing or terminating the collaboration. This confirms that Partnership participation is Party-based and is not an Ecosystem Participant-to-Participant relationship.

`CollaborationArrangement` is explicitly Partnership-owned, versioned collaboration terms. Its source states that it is not a legal contract, document repository, workflow engine or financial ledger. It requires an active Partnership, validates tenant and partnership identity, records append-only terms revisions, and activates terms after the configured approvals. This supports the existing boundary: Venture references Partnership and possibly its arrangement, but does not own participants, contextual roles, terms or approvals. General legal contract lifecycle remains a separate capability.

The Partnership Application source also exposes explicit ports for `IdempotencyExecutor`, `PartnershipOutbox`, `PartnershipAuthorization`, `PartnershipUnitOfWork`, and `TrustedActorContext`. The idempotency contract is tenant/key scoped and requires same-key/different-fingerprint failure; its adapter contract requires atomic persistence with operation repository and outbox writes. The outbox port explicitly requires appending in the same transaction as aggregate and idempotency writes. TrustedActorContext carries TenantId, PartyRef actor and authenticated subject. These are stronger domain-specific application contracts than the generic Foundation EventPublisher alone, but they are Partnership-owned interfaces and must not be imported into Venture as a dependency. They provide a pattern to reconcile with Core/Foundation owners when defining neutral platform-wide idempotency/outbox contracts.

### Ecosystem persistence evidence

The Ecosystem JDBC source tree currently exposes concrete adapters for Party, PartyIdentityAssociation and PartyParticipantAssociation. The inspected `JdbcPartyRepository` documents Party identity as global and deliberately not tenant-owned; lifecycle writes use optimistic version checks. The inspected `JdbcPartyParticipantAssociationRepository` scopes reads and lifecycle writes by TenantId and persists the Party↔Participant business-role association. This distinction is important: a globally canonical Party identity can participate in tenant-scoped business contexts without making the Party itself tenant-owned.

Only selected Java persistence adapters were inspected in this increment. Their schema/migration ownership, complete transaction composition, Participant persistence, Party/Organization cross-validation, and event/outbox consumers remain unverified. Do not infer the full persistence model or database constraints from these two adapter classes.

### Updated Venture integration rule

- Venture's subject/owner/beneficiary references should resolve to canonical Party identity (and Organization profile where appropriate), subject to an approved typed public reference contract and tenant authorization rules.
- A Venture may reference Partnership as a collaboration context; Partnership itself owns its Party participants and roles.
- Ecosystem Participant is a distinct ecosystem participation/provider identity. Only use it when the Venture itself needs an ecosystem-facing participation identity; do not substitute it for Party or Partnership.
- Ecosystem ParticipantRelationship and Partnership must remain distinct. No mapping is assumed until a public adapter contract defines directionality, tenant scope, role semantics and lifecycle synchronization.
- Venture must not embed Party, Organization, Participant, PartyParticipantAssociation, PartnershipParticipant or CollaborationArrangement records.


## 8. Identity, Asset, History and Document contract follow-up

This increment inspected the current public repository overviews, root Maven descriptors, and selected architecture/agent contracts for Identity, Asset, History and Document. Findings below distinguish declared ownership from source-level implementation proof.

### Identity

The Identity README and contributor contract define canonical Person/Organization subjects, identity-owned profile/contact/address data and external identity links. Identity explicitly excludes credentials/authentication, MFA, sessions, authorization, tenant lifecycle and membership. Its intended cross-capability surface includes a small framework-free `numou-identity-contract` artifact and a typed `SubjectReference`; the README/AGENTS describe this as the stable reference consumers should use.

The root reactor declares separate contract, domain, application and adapter modules and consumes the shared Numou parent/BOM from GitHub Packages. The contract module POM is present, but the expected `SubjectReference.java` path was not found at the guessed source location in this inspection. Therefore the exact package, serialization shape, stability guarantees, and clean external artifact resolution remain unverified. Venture must not invent a local SubjectReference clone or infer authentication/tenant membership from a subject reference. Before integration, inspect the actual contract source and verify its published artifact.

### Asset

The Asset root POM declares a four-part reactor: domain, SPI, application and adapter. Its root description assigns fixed-asset, lease-accounting and construction-in-progress capabilities to Asset. The domain POM depends on shared `numou-foundation`; the SPI depends on the Asset domain artifact. This confirms the intended module layering and that Asset is a distinct owner, but does not establish the exact public asset-reference type, lifecycle, tenant rules, persistence schema, or publication state.

Venture may keep opaque, typed references to Asset-owned records; it must not embed asset aggregates, fixed-asset accounting, depreciation, lease accounting or construction-in-progress state. Verify the Asset SPI/domain reference contract and migration/adapter behavior before introducing a compile-time integration.

### History

The History architecture contract distinguishes historical knowledge from operational audit records, producing-domain integration events and workflow execution records. Producing domains remain authoritative for their business state and event semantics; producers own versioned integration contracts and must capture publication intent atomically with the state change, normally through an outbox. History is a consumer, not an event broker, generic audit store or workflow journal.

The History repository overview describes a PostgreSQL-authoritative graph relationship store, forced row-level tenant isolation, transactional projection-event capture, fenced outbox delivery, and disposable Neo4j projections. Its contributor policy further states that producers own domain state and event semantics while shared event/outbox infrastructure owns transport. These are explicit architecture contracts; this pass did not independently execute History migrations/tests or inspect every adapter implementation. Venture therefore continues to emit its own capability events through an outbox port and must not depend on History or use it as its operational event store.

### Document

The Document README and ownership contract assign document identity, metadata, classification, lifecycle, immutable versions, upload sessions, scan decisions and evidence links to Document; binary persistence belongs to the separate storage SPI/providers. Consumer capabilities retain stable Document references rather than document aggregates or bytes. The contract requires tenant-scoped access, immutable version semantics, fail-closed scan decisions, atomic outbox capture and at-least-once delivery with event-ID deduplication.

The repository overview describes separate document, storage-provider and optional Identity bridge areas, with the Identity integration isolated so the core Document adapter does not require the Identity adapter. These are documented contracts, not independent proof that every adapter and migration satisfies them. Venture should reference Document IDs/version IDs only where the use case requires evidence or supporting material; it must not own document metadata, bytes, scan state or download authorization.

### Repository discovery and unresolved owners

A repository search for `numou-contract` and `numou-workflow` did not return dedicated repositories in the current organization search. This is not proof that the capabilities do not exist: Contract may be represented under another repository/module name, and the workflow capability may remain inside Numou Core or another platform repository. No Contract or Workflow integration contract is approved by this increment.

### Integration decisions

- Identity subject references, Asset references and Document references remain externally owned identifiers. Venture stores only typed references after their public contracts and tenant authorization semantics are verified.
- History is not a dependency for Venture writes or event delivery. Venture's event/outbox port remains an application boundary; a concrete shared transport contract must be verified independently.
- Workflow execution and contract lifecycle remain outside Venture. Do not add substitute aggregates while repository ownership is unresolved.
- No new Maven dependency, persistence adapter, API endpoint, or cross-capability event schema is introduced by this audit increment.

### Remaining M0 gates

1. Inspect exact Identity contract source, package and published artifact; verify clean external consumption.
2. Inspect Asset public domain/SPI references, persistence mappings, migrations, transaction/outbox behavior and consumers.
3. Inspect History PostgreSQL adapter/migrations and the concrete transaction/outbox path relevant to producer integrations.
4. Locate the authoritative Contract and Workflow owners and inspect their public contracts.
5. Complete the original Core monorepo and downstream consumer/deployment inventory, including current tree, migration ownership and package publication evidence.


## 9. Fresh Core, Identity and Ecosystem source verification (2026-12-29)

A recursive Git tree was successfully retrieved for the current `andalus-ai/numu/core` subtree. This supersedes the earlier note that a recursive tree could not be obtained, but it does not close the complete monorepo inventory: `common/`, developer-platform, scripts, all migrations, consumers, deployments and publication evidence still require review.

### 9.1 Canonical subject contract is now located

The Identity contract module contains:

- Artifact: `tech.kayys.numou:numou-identity-contract:0.1.0-SNAPSHOT`.
- Source: `tech.kayys.numou.identity.contract.subject.CanonicalSubjectReference`.
- Shape: `UUID subjectId` plus stable lower-case `subjectType`, restricted to `person` or `organization`.
- Semantics: identifies a canonical Person or Organization only. It does not establish authentication, principal ownership, tenant membership, representation authority, roles or permissions.

This is not named `SubjectReference`; the exact public type is `CanonicalSubjectReference`. Its POM inherits from the Identity reactor, but clean external publication/resolution was not tested. Do not copy it into Venture or add a dependency until the contract artifact is consumable from a clean downstream build.

Ecosystem also has an internal `IdentitySubjectRef(issuer, subject)` used for identity-provider subject linkage. It is a different concept and must not be confused with `CanonicalSubjectReference`. Party identity, external authentication subject linkage and authorization remain separate.

### 9.2 Party, Organization and Participant source findings

The live source confirms:

- `Party` is the canonical cross-domain identity for a Person or Organization and owns identity kind/lifecycle only.
- `Organization` is a separate profile aggregate keyed by the same Party identity; it is not a second canonical identity.
- `PartyRef` is a small Ecosystem reference containing typed PartyId and PartyKind.
- `Participant` is a separate ecosystem participation aggregate with its own ParticipantId, code, name, type and lifecycle. It has optional raw organization UUID and optional tenant UUID; the source explicitly allows external providers without an owning tenant.
- `PartyParticipantAssociation` is the explicit tenant-scoped business association between Party and Participant. Its role is classification, not authorization or tenant membership.
- `ParticipantRelationship` is between Participant IDs and is not Partnership collaboration.

The V3 Party↔Participant migration uses a tenant-scoped unique active key and tenant-scoped lookup indexes. The inspected schema has a foreign key to Party but no declared foreign key from participant_id to an Ecosystem Participant table. This is an integrity question for the Core/Ecosystem owner; Venture must not attempt to repair it by embedding Participant state.

The unresolved Party/Organization versus Participant overlap remains real. No verified migration/crosswalk or deprecation contract was found. Venture should reference canonical Party/Organization subjects through the Identity contract when available, and use Participant only for explicitly ecosystem-facing participation. It must not assume a Participant is a Party alias.

### 9.3 Foundation context and event/outbox source findings

The current Foundation source defines:

- `TenantId(UUID)` in the Foundation domain artifact.
- `ExecutionContext` in Foundation application, carrying tenant, correlation/causation, actor, trace/span, time, locale and timezone.
- `ActorId(String)`, with system and anonymous values; actor identifiers are not restricted to UUIDs.
- `requireTenant()` for tenant-scoped operations.

This exposes an integration mismatch in Venture's current application boundary: `VentureCommandContext` and domain provenance use UUID actor IDs, while Foundation ActorId is a string and supports non-human/service actors. A production Foundation adapter must define a lossless actor mapping; blindly parsing ActorId as UUID is invalid. The current Venture domain remains framework-free, but actor representation must be resolved before production context integration.

The Core reliability source defines `OutboxEntry` around the canonical `EventEnvelope<BusinessEvent>`. Its JDBC append port accepts a caller-owned, auto-commit-disabled connection and explicitly does not commit, roll back or close it, allowing producer state and event append to share a transaction. This is stronger source-level evidence than the generic Foundation EventPublisher port. However, this pass did not yet verify the complete producer-side adapter wiring, all migrations, or a clean consumer dependency path. Do not claim Venture has transactional outbox support or introduce a reliability dependency yet.

### 9.4 Revised integration decisions

- Keep the new generic source-formation command independent of Deal and Identity. Its source identity is opaque and its caller must validate/authorize the source decision.
- Do not add Party/Participant aggregates or local copies to Venture. Resolve the canonical Identity contract and Party/Participant crosswalk with Core owners.
- Do not map Foundation ActorId to UUID by parsing. Resolve the platform-wide actor identifier contract before replacing Venture's current UUID actor boundary.
- Do not add Foundation, Identity or Reliability Maven dependencies until their clean downstream artifact resolution and required transitive dependency graph are proven.
- M0 remains open for full Core tree reconciliation, migration/consumer inventory, concrete outbox transaction path, Contract/Workflow ownership, and clean artifact publication.
