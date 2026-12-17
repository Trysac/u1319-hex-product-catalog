package io.github.trysac.hex_product_catalog.domain;

/** A domain event raised by an aggregate. */
public sealed interface DomainEvent permits ProductAdded {}
