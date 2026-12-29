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

## 3.8 Deal repository is currently empty; formation integration is blocked on a source contract

The inspected `andalus-ai/numou-deal` repository returned GitHub's explicit empty-repository response for README, AGENTS and root POM. There is therefore no current Deal source contract, implementation, event schema or Maven module to integrate against in that repository.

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
