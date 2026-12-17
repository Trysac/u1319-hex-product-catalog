package io.github.trysac.hex_product_catalog.application;

import io.github.trysac.hex_product_catalog.application.port.ProductRepository;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.util.Objects;
import java.util.Optional;

/** Use case that finds a product by SKU. */
public final class FindProduct {

  private final ProductRepository repository;

  /**
   * Creates the use case.
   *
   * @param repository the outbound repository port
   * @throws NullPointerException when {@code repository} is null
   */
  public FindProduct(ProductRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Finds a product by SKU.
   *
   * @param sku the SKU to look up
   * @return the product, or empty when it does not exist
   * @throws NullPointerException when {@code sku} is null
   */
  public Optional<Product> handle(Sku sku) {
    Objects.requireNonNull(sku, "sku");
    return repository.findBySku(sku);
  }
}
