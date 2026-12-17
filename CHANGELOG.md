# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Added hexagonal product catalog: framework-free domain (`Product`, `Category`, sealed domain events), use cases `AddProduct`, `FindProduct`, `ListCategory`, the `ProductRepository` port with an in-memory adapter, and two inbound HTTP adapters (JDK `HttpServer` and Javalin) serving `GET /products/{sku}` and `POST /products`, verified by one shared contract test and ArchUnit layer rules.
- Initial project structure from the factory utility template.
