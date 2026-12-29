# Hexagonal Architecture — Venture

**Status:** Architecture decision; incremental implementation.  
**Decision:** Venture follows ports-and-adapters (hexagonal) architecture. The domain is the center; application use cases orchestrate it; inbound and outbound adapters remain replaceable and depend inward.

## Layers and dependency rules

```text
Inbound adapters (REST, messaging, CLI, scheduler)
                 |
                 v
Application inbound ports (use cases / commands / queries)
                 |
                 v
Application services -----> Application outbound ports
                 |                         ^
                 v                         |
              Domain                 Outbound adapters
          (pure Java)           (persistence, outbox, auth,
                                  identity, telemetry, etc.)
```

Allowed dependency direction:

- `domain` depends on the JDK only.
- `application` may depend on `domain` and its own port contracts.
- `adapter.in` may depend on application inbound ports and transport libraries.
- `adapter.out` implements application outbound ports and may depend on approved infrastructure libraries.
- Composition/bootstrap code wires adapters to ports. Domain and application must never depend on adapters.

## Current repository state

The first increments placed domain types in `domain` and application use cases plus outbound port interfaces in a single `application` package inside one lightweight Maven artifact. That is a partial hexagonal implementation, not a complete ports-and-adapters runtime.

Existing application contracts include:

- `VentureApplicationService`: application use cases (register, read, revise, transition, link/unlink references).
- `VentureRepository`: tenant-scoped persistence outbound port.
- `VentureUnitOfWork` / `VentureTransaction`: transaction boundary and scoped port access.
- `VentureIdempotency`: idempotent command receipt outbound port.
- `VentureOutbox`: event publication-intent outbound port.
- `VentureAccessPolicy`: authorization outbound port.
- `VentureCommandContext`: trusted tenant/actor/correlation context supplied by the host.

No inbound HTTP/messaging adapter, concrete persistence adapter, concrete outbox adapter, production authorization adapter, or composition root is implemented. The current in-memory tests are contract tests, not production durability evidence.

## Target package layout

```text
tech.kayys.numou.venture
├── domain
├── application
│   ├── port
│   │   ├── in       # use-case interfaces / command-query contracts
│   │   └── out      # repository, unit-of-work, idempotency, outbox, policy ports
│   └── service      # use-case implementations
├── adapter
│   ├── in           # REST, messaging, CLI adapters
│   └── out          # persistence, outbox, identity/security, telemetry adapters
└── bootstrap        # composition and dependency wiring
```

The target layout is a package boundary, not a mandate to create empty frameworks or speculative adapters. The next code refactor should move the existing application contracts into `application.port.out`, expose use cases through `application.port.in`, and move the implementation into `application.service` while preserving behavior and compatibility where consumers exist. Do that before introducing infrastructure.

## Adapter implementation gates

Concrete adapters are intentionally gated by M0 evidence:

1. Persistence: verify Foundation identifiers/context, repository conventions, schema ownership, migrations, optimistic locking and clean artifact consumption.
2. Outbox: verify the platform's transactional outbox envelope, transaction manager and delivery semantics. Never claim atomicity from an interface alone.
3. Authorization: integrate trusted actor and capability policy; fail closed; never accept tenant/actor identity from request payloads.
4. Inbound transport: add only after an actual consumer and versioned API/event contract are identified.
5. Bootstrap: wire adapters without leaking framework types into domain/application.

## Architecture verification

Every implementation increment must test that domain has no infrastructure dependencies, application has no adapter dependencies, and adapters point inward. Prefer a lightweight dependency rule test or the repository's established architecture-test library after verifying existing Numou conventions. Do not add an unverified architecture-test dependency solely for appearance.

## Consequences

- Database, broker, HTTP framework and identity provider remain replaceable.
- Unit tests can exercise use cases through fake outbound ports.
- Domain remains usable in modular monolith, service, batch or embedded composition.
- Production readiness is not claimed until concrete adapters and integration tests prove tenant isolation, transaction atomicity, idempotency, concurrency and delivery behavior.
