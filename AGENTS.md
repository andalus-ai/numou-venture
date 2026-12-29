# Numou Venture Contributor Guidelines

The Numou Core AGENTS.md, capability catalog, Domain Capability Matrix, and Capability Packaging and Composition Contract also apply.

## Before changing code

1. Read the README and architecture documents in this repository.
2. Inspect existing Numou Core and sibling capability contracts before adding concepts or dependencies.
3. Confirm that the invariant belongs to Venture. Do not duplicate Identity, Partnership, Contract, Project, Asset, Finance, Syirkah, Workflow, History, or BOS behavior.
4. Inventory actual Maven parent/BOM versions and published artifacts. Do not invent build coordinates or assume a root Maven reactor exists.
5. Make changes in coherent, testable increments with explicit acceptance criteria.

## Domain boundaries

- Venture owns the identity, purpose, scope, structure, and lifecycle of a business undertaking.
- Use stable references to parties, organizations, partnerships, contracts, projects, assets, and workspaces. Never import sibling persistence entities.
- A Venture is not a legal entity by default.
- A Venture is not a Project, Partnership, Deal, Contract, Syirkah arrangement, or BOS workspace.
- Keep religious, legal, regulatory, industry, and jurisdictional policies optional and versioned.

## Engineering constraints

- Keep domain code independent of Quarkus, CDI, HTTP, persistence frameworks, brokers, cloud SDKs, and vendor infrastructure.
- Enforce tenant isolation and trusted actor context at application boundaries.
- Use typed identifiers, explicit transitions, optimistic concurrency, idempotent commands, and revision history where appropriate.
- Publish versioned contracts and events with tenant, actor, correlation, causation, and event identity where applicable.
- Use outbox/inbox or equivalent durable delivery where required.
- Define retries, compensation, reconciliation, and manual resolution for cross-capability workflows; do not claim distributed ACID transactions.
- Do not silently overwrite historical venture facts or lifecycle decisions.
- Do not imply profitability, investment suitability, solvency, regulatory approval, or Sharia certification.

## Testing and documentation

Test domain invariants, transitions, tenant boundaries, effective dates, authorization, idempotency, concurrency, and event/outbox behavior. Add architecture tests for forbidden dependency directions. Run the narrowest available Maven reactor and report exact commands/results. Never claim unverified builds or tests.

Update ownership, lifecycle, ADR, and roadmap documents when boundaries or public behavior change. Keep this file a concise policy index.


## Hexagonal architecture

- Follow the ports-and-adapters decision in [HEXAGONAL-ARCHITECTURE.md](docs/architecture/HEXAGONAL-ARCHITECTURE.md).
- Domain depends only on the JDK; application depends on domain and application-owned ports; adapters depend inward.
- Keep inbound transport, persistence, broker, identity/security, and framework wiring outside domain/application.
- Current application classes are a partial implementation: use cases and outbound ports still share one package. Do not describe the repository as having complete adapters until concrete adapters, inbound ports, and composition wiring exist.
- Refactor package boundaries before adding infrastructure. Preserve existing use-case behavior and test contracts during the move.
