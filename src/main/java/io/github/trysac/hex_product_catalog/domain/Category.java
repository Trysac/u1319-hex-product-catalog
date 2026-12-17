package io.github.trysac.hex_product_catalog.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A category aggregate that groups products and enforces its capacity invariant.
 *
 * <p>Adding a product raises a {@link ProductAdded} domain event, drained by the application layer.
 */
public final class Category {

  /** The maximum number of products a category holds. */
  public static final int MAX_PRODUCTS = 500;

  private final CategoryId id;
  private final String name;
  private final List<Product> products = new ArrayList<>();
  private final List<DomainEvent> events = new ArrayList<>();

  /**
   * Creates an empty category.
   *
   * @param id the category identifier
   * @param name the category name, 1..200 characters
   * @throws NullPointerException when {@code id} or {@code name} is null
   * @throws InvalidProductException when the name is blank or over 200 characters
   */
  public Category(CategoryId id, String name) {
    this.id = Objects.requireNonNull(id, "id");
    this.name = Objects.requireNonNull(name, "name");
    if (name.isBlank() || name.length() > Product.MAX_NAME_LENGTH) {
      throw new InvalidProductException(
          "category name must be 1.." + Product.MAX_NAME_LENGTH + " characters");
    }
  }

  /**
   * Returns the category identifier.
   *
   * @return the identifier
   */
  public CategoryId id() {
    return id;
  }

  /**
   * Returns the category name.
   *
   * @return the name
   */
  public String name() {
    return name;
  }

  /**
   * Returns an unmodifiable view of the products.
   *
   * @return the products of this category
   */
  public List<Product> products() {
    return Collections.unmodifiableList(products);
  }

  /**
   * Adds a product to this category and raises a {@link ProductAdded} event.
   *
   * @param product the product to add
   * @throws NullPointerException when {@code product} is null
   * @throws InvalidProductException when the product belongs to another category
   * @throws CategoryFullException when the category already holds {@value #MAX_PRODUCTS} products
   */
  public void add(Product product) {
    Objects.requireNonNull(product, "product");
    if (!product.categoryId().equals(id)) {
      throw new InvalidProductException("product belongs to another category");
    }
    if (products.size() >= MAX_PRODUCTS) {
      throw new CategoryFullException("category " + id.value() + " is full");
    }
    products.add(product);
    events.add(new ProductAdded(product.sku(), id));
  }

  /**
   * Returns and clears the pending domain events.
   *
   * @return the events raised since the last drain
   */
  public List<DomainEvent> drainEvents() {
    List<DomainEvent> drained = List.copyOf(events);
    events.clear();
    return drained;
  }
}
