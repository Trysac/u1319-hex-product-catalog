# Domain (ubiquitous language)

Despite the file name, this document is in English.

## Glossary

| Term | Meaning |
|---|---|
| Product | A catalog item identified by a SKU, with a name, a price and one category |
| SKU | Stock-keeping unit, exactly `[A-Z]{3}-[0-9]{4}` (for example `ABC-1234`) |
| Category | An aggregate that groups at most 500 products |
| Catalog | The set of all products, persisted through the `ProductRepository` port |
| Domain event | A fact raised by an aggregate, here `ProductAdded` |
| Port | An interface owned by the application layer; outbound ports are implemented by adapters |

## Aggregates and invariants

### Product

- The SKU matches `[A-Z]{3}-[0-9]{4}` exactly.
- The name is 1..200 characters and not blank.
- The price is at least `0.01`.
- The category identifier is present and 1..64 characters.

Violations raise `InvalidProductException` (code `invalid_product`).

### Category

- The name is 1..200 characters and not blank.
- A category holds at most 500 products; adding the 501st raises
  `CategoryFullException` (code `category_full`).
- A category only accepts products whose `categoryId` equals its own identifier.
- Adding a product raises a `ProductAdded` domain event, drained by `drainEvents()`.

## Context map

```
+-----------------------------------------------------------+
| bootstrap (wiring)                                        |
|  CatalogBootstrap                                          |
+------------------+--------------------------+--------------+
                   |                          |
        +----------v----------+    +----------v----------+
        | adapters.inbound    |    | adapters.outbound    |
        | JdkHttpServerAdapter|    | InMemoryProduct      |
        | JavalinAdapter       |    | Repository           |
        | ProductHttpApi       |    +----------+----------+
        +----------+----------+               |
                   | calls                    implements
        +----------v--------------------------+----------+
        | application: AddProduct, FindProduct, ListCategory |
        | ports: ProductRepository, DomainEventPublisher     |
        +--------------------------+--------------------------+
                                   | uses
        +--------------------------v--------------------------+
        | domain: Product, Category, Sku, CategoryId,        |
        | DomainEvent (sealed), ProductAdded                 |
        +---------------------------------------------------+
```

Dependencies always point inward; the domain imports nothing outside the JDK.
