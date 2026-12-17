package io.github.trysac.hex_product_catalog.domain;

/**
 * Raised when a product is added to a category.
 *
 * @param sku the SKU of the added product
 * @param categoryId the category the product was added to
 */
public record ProductAdded(Sku sku, CategoryId categoryId) implements DomainEvent {}
