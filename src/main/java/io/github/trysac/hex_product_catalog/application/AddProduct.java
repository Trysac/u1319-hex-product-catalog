package io.github.trysac.hex_product_catalog.application;

import io.github.trysac.hex_product_catalog.application.port.DomainEventPublisher;
import io.github.trysac.hex_product_catalog.application.port.ProductRepository;
import io.github.trysac.hex_product_catalog.domain.Category;
import io.github.trysac.hex_product_catalog.domain.CategoryFullException;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.ProductAdded;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.math.BigDecimal;
import java.util.Objects;

/** Use case that adds a product to the catalog. */
public final class AddProduct {

  private final ProductRepository repository;
  private final DomainEventPublisher publisher;

  /**
   * Creates the use case.
   *
   * @param repository the outbound repository port
   * @param publisher the outbound event publisher port
   * @throws NullPointerException when a port is null
   */
  public AddProduct(ProductRepository repository, DomainEventPublisher publisher) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.publisher = Objects.requireNonNull(publisher, "publisher");
  }

  /**
   * Adds a product.
   *
   * @param command the product to add
   * @return the saved product
   * @throws NullPointerException when {@code command} is null
   * @throws CategoryFullException when the category already holds {@value Category#MAX_PRODUCTS}
   *     products
   */
  public Product handle(Command command) {
    Objects.requireNonNull(command, "command");
    Product product =
        new Product(command.sku(), command.name(), command.price(), command.categoryId());
    if (repository.countByCategory(product.categoryId()) >= Category.MAX_PRODUCTS) {
      throw new CategoryFullException("category " + product.categoryId().value() + " is full");
    }
    Product saved = repository.save(product);
    publisher.publish(new ProductAdded(saved.sku(), saved.categoryId()));
    return saved;
  }

  /**
   * The input of {@link AddProduct#handle(Command)}.
   *
   * @param sku the SKU of the product
   * @param name the display name
   * @param price the price
   * @param categoryId the category identifier
   */
  public record Command(Sku sku, String name, BigDecimal price, CategoryId categoryId) {}
}
