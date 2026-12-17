# Architecture

## Overview

The catalog is a single Maven module whose four layers are top-level packages under
`io.github.trysac.hex_product_catalog`:

- `domain` — pure Java 21, imports nothing outside the JDK. Aggregates (`Product`, `Category`)
  enforce their invariants in their own methods, value objects are immutable records that
  validate in the compact constructor, and aggregates raise domain events (a sealed interface
  `DomainEvent` permitting the record `ProductAdded`).
- `application` — use cases (`AddProduct`, `FindProduct`, `ListCategory`) and outbound ports
  (`ProductRepository`, `DomainEventPublisher`) as interfaces. Imports only `domain`.
- `adapters` — inbound web (`ProductHttpApi` shared semantics, `JdkHttpServerAdapter`,
  `JavalinAdapter`) and outbound persistence (`InMemoryProductRepository`, max 10 000 entries
  with oldest-first eviction). May import `application` and `domain`.
- `bootstrap` — `CatalogBootstrap` wires the ports and starts either inbound adapter.

## Design decisions

- **Single-module packages as layers.** The factory build file is fixed to one Maven module, so
  the hexagonal layers are top-level packages instead of Maven modules. ArchUnit tests in
  `src/test/java/.../architecture/HexagonalArchitectureTest.java` enforce the same rules a
  multi-module build would: the domain is framework-free, dependencies point inward, ports
  are interfaces, and neither the domain nor the application calls adapters or bootstrap.
- **Two inbound adapters.** The JDK `HttpServer` adapter proves the domain runs without any
  framework; the Javalin adapter (`io.javalin:javalin` 6.7.0, runtime) shows a realistic
  framework front. Both delegate to one framework-free `ProductHttpApi`, and one shared
  contract test (`ProductHttpContractTest`) verifies both against the same assertions.
- **Event handling.** Aggregates collect `DomainEvent` instances; the `AddProduct` use case
  drains nothing from the aggregate but publishes a `ProductAdded` event through the
  `DomainEventPublisher` port after a successful save. The bootstrap wires a no-op publisher;
  a messaging adapter can replace it without touching the domain.
- **In-memory persistence.** `InMemoryProductRepository` caps the store at 10 000 entries and
  evicts the oldest inserted entry, so untrusted traffic cannot grow it without bound.
- **Request limits.** HTTP bodies are capped at 4096 bytes; product names at 200 characters;
  category identifiers at 64 characters; categories at 500 products.

## Deviations from the request

- `scripts/bench.sh` cannot be added: `scripts/` is not an allowed path for this change. The
  benchmark procedure (5 runs, startup time in ms and resident memory in MB of both
  adapters) is documented in `docs/PROJECT.md` with the exact commands to run it.
- Quarkus native compilation is future work; see the ADR recorded for this change.
