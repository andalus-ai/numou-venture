# Hexagonal Architecture — Venture

**Decision:** Venture follows the established Numou Maven reactor convention and ports-and-adapters dependency rules.

## Repository modules

```text
numou-venture/
├── pom.xml                         # numou-parent child; reactor aggregator
├── numou-venture-domain/            # aggregates, value objects, policies
└── numou-venture-application/       # driving/driven ports and use cases
```

The root reactor inherits `tech.kayys.numou:numou-parent:0.1.0-SNAPSHOT`. This follows the module convention used by `numou-bos` and `numou-syirkah`. The application module depends on the domain module; the domain module does not depend on application.

## Application package layout

```text
tech.kayys.numou.venture
├── domain/
└── application/
    ├── port/
    │   ├── in/                     # VentureCommands, VentureQueries
    │   └── out/                    # repository, transaction, outbox, idempotency, authorization
    └── service/                    # VentureApplicationService
```

This follows the explicit package convention in `numou-deal`: callers use inbound ports, use-case services implement those ports, and services depend on application-owned outbound contracts.

## Dependency rules

- Domain depends only on the JDK and has no dependency on application, adapters, transport or frameworks.
- Application depends on domain and its own ports.
- Inbound adapters translate external requests into application inbound-port calls; they must not create an alternate write path directly into aggregates.
- Outbound adapters implement application outbound ports and depend inward on application/domain.
- Composition code is the only place that wires adapter implementations to application services.
- No transport DTO, JDBC entity, broker type, or framework type leaks into domain/application contracts.

## Current implementation

- `numou-venture-domain`: actual Maven module containing Venture aggregate, value objects, lifecycle policy and domain tests.
- `numou-venture-application`: actual Maven module containing `VentureCommands`, `VentureQueries`, outbound port contracts, `VentureApplicationService`, application contract tests, and ArchUnit dependency rules.
- No concrete persistence, outbox, HTTP, messaging, authorization-provider or bootstrap adapter is implemented yet. These are not represented by empty placeholder modules.

## Adapter module policy

The next adapter module must be named for a real implementation (for example, a JDBC persistence adapter), not a generic empty `adapter` artifact. Before implementation, M0 must verify:

1. Foundation tenant/actor context and artifact publication.
2. Supported persistence technology, migration ownership, optimistic-locking conventions and schema lifecycle.
3. Transaction manager and atomic aggregate/idempotency/outbox behavior.
4. Event envelope, delivery semantics and consumer contracts.
5. Real inbound API/event consumers and their versioned contracts.

An adapter must include production code, configuration, migrations where relevant, adapter tests, and integration tests. A package marker or interface alone is not an adapter.

## Verification

The application module uses ArchUnit to assert:
- domain packages do not depend on application or adapters;
- application packages do not depend on adapters;
- inbound ports do not depend on service implementations.

The Maven reactor and CI must verify the shared Numou parent, module graph, compilation and tests. In-memory application tests prove use-case/port behavior only; they do not prove durable database transaction or outbox guarantees.
