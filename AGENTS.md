# Numou Venture Contributor Guidelines

The Numou Core AGENTS.md, capability catalog, Domain Capability Matrix, and Capability Packaging and Composition Contract also apply.

## Before changing code

1. Read the README and architecture documents in this repository.
2. Inspect existing Numou Core and sibling capability contracts before adding concepts or dependencies.
3. Confirm that the invariant belongs to Venture. Do not duplicate Identity, Partnership, Contract, Project, Asset, Finance, Syirkah, Workflow, History, or BOS behavior.
4. Follow the established Numou Maven reactor convention. Verify the shared `numou-parent` and any required Foundation artifacts in CI before adding dependencies.
5. Make changes in coherent, testable increments with explicit acceptance criteria.

## Domain boundaries

- Venture owns the identity, purpose, scope, structure, and lifecycle of a business undertaking.
- Use stable references to parties, organizations, partnerships, contracts, projects, assets, and workspaces. Never import sibling persistence entities.
- A Venture is not a legal entity by default.
- A Venture is not a Project, Partnership, Deal, Contract, Syirkah arrangement, or BOS workspace.
- Keep religious, legal, regulatory, industry, and jurisdictional policies optional and versioned.

## Engineering constraints

- Keep domain code independent of application, adapters, Quarkus, CDI, HTTP, persistence frameworks, brokers, cloud SDKs, and vendor infrastructure.
- Keep application code dependent only on domain and application-owned port contracts. Keep concrete adapters in separate modules/packages and make them depend inward.
- Use `application.port.in`, `application.port.out`, and `application.service`; callers depend on inbound ports, not concrete services.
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

- Follow the Maven module and ports-and-adapters structure in [HEXAGONAL-ARCHITECTURE.md](docs/architecture/HEXAGONAL-ARCHITECTURE.md).
- Preserve the reactor boundary: `numou-venture-domain` has no dependency on application; `numou-venture-application` depends on domain; future adapter modules depend on application/domain.
- Do not add empty adapter modules. Add a concrete adapter module only when its contracts, persistence/transport implementation, migrations, and tests are scoped and verified.
- Keep callers dependent on inbound ports, not application service classes.
