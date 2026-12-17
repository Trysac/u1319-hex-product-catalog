# Quarkus native compilation is future work

Status: accepted (generated, pending human review)

## Context

The acceptance items ask for a startup/memory comparison of the two inbound adapters, and native compilation would improve both. The factory build file is fixed: one Maven module, Java 21, no GraalVM toolchain, and agents must not edit pom.xml or add build manifests.

## Decision

Quarkus native compilation is recorded as future work. The domain and application layers already import nothing outside the JDK, so a later AOT build requires only a new build file and bootstrap wiring; no domain or application code changes.

## Consequences

Startup and memory of the two inbound adapters cannot be AOT-compiled today; the benchmark procedure is documented in docs/PROJECT.md and can be re-run against a GraalVM build once the build file allows it.
