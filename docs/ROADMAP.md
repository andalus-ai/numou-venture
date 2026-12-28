# Numou Venture Roadmap

**Status:** Architecture baseline; milestones are proposals pending source inventory and contract alignment.

## M0 — Source and consumer audit

- Search Numou Core and sibling repositories for venture, undertaking, business-unit, portfolio, and formation concepts.
- Identify source roots, aggregates, APIs, events, persistence schemas, migrations, tests, and consumers.
- Compare boundaries with Partnership, Project, Development, CRM/Customer, Marketplace, Finance, and BOS.
- Record source-to-target inventory and migration decisions.
- Confirm parent POM, platform BOM, event envelope, tenant context, and error-code conventions.
- Acceptance: ownership and migration inventory reviewed before implementation.

## M1 — Domain foundation

- Define typed VentureId and tenant-scoped aggregate.
- Implement registration, profile revision, and lifecycle transitions.
- Add transition policy, effective-date, revision, and optimistic-concurrency invariants.
- Test valid/invalid transitions, tenant boundaries, and historical immutability.
- Acceptance: framework-neutral domain module builds and tests independently.

## M2 — Application contracts

- Define trusted actor/tenant context and authorization ports.
- Define register, revise, transition, link-reference, and formation-handoff use cases.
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
