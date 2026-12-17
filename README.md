# hex-product-catalog

Hexagonal product catalog whose domain is portable between frameworks: a framework-free
Java 21 domain, two interchangeable inbound HTTP adapters (the JDK `HttpServer` and Javalin),
and a measured startup and memory comparison. MIT licensed, open source.

## Public API

- Use cases: `AddProduct`, `FindProduct`, `ListCategory`
- Port: `ProductRepository` (outbound, implemented by the in-memory adapter)
- HTTP: `GET /products/{sku}` (200 or 404), `POST /products` (201 or 400)

## Usage

```java
var catalog = CatalogBootstrap.catalog();
catalog.addProduct().handle(new AddProduct.Command(
    new Sku("ABC-1234"), "Cordless drill",
    new BigDecimal("9.99"), new CategoryId("tools")));
Javalin app = CatalogBootstrap.startJavalinServer(7000);
```

## Layers

| Package | Content |
|---|---|
| `io.github.trysac.hex_product_catalog.domain` | Pure Java 21: `Product`, `Category`, `Sku`, `CategoryId`, sealed domain events |
| `io.github.trysac.hex_product_catalog.application` | Use cases and outbound ports (`ProductRepository`, `DomainEventPublisher`) |
| `io.github.trysac.hex_product_catalog.adapters` | Inbound web (JDK `HttpServer`, Javalin) and outbound persistence (in-memory) |
| `io.github.trysac.hex_product_catalog.bootstrap` | Wiring and startup |

Dependencies always point inward; ArchUnit tests in `src/test` enforce it.

## How to verify

```bash
mvn dependency:go-offline
mvn test
java scripts/Check.java
```

`mvn test` runs the domain and application unit tests, the adapter contract tests (loopback
only, no Docker and no network beyond `localhost`) and the ArchUnit layer rules. `java
scripts/Check.java` additionally runs format, lint, coverage (>= 80%), documentation, secret
scan and vulnerability checks.

See `docs/dominio.md` for the ubiquitous-language glossary and `docs/PROJECT.md` for the
adapter benchmark methodology.
