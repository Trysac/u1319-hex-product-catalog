package io.github.trysac.hex_product_catalog.application;

import io.github.trysac.hex_product_catalog.application.port.ProductRepository;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Product;
import java.util.List;
import java.util.Objects;

/** Use case that lists the products of a category. */
public final class ListCategory {

  private final ProductRepository repository;

  /**
   * Creates the use case.
   *
   * @param repository the outbound repository port
   * @throws NullPointerException when {@code repository} is null
   */
  public ListCategory(ProductRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Lists the products of a category.
   *
   * @param categoryId the category identifier
   * @return the products of the category
   * @throws NullPointerException when {@code categoryId} is null
   */
  public List<Product> handle(CategoryId categoryId) {
    Objects.requireNonNull(categoryId, "categoryId");
    return repository.findByCategory(categoryId);
  }
}
