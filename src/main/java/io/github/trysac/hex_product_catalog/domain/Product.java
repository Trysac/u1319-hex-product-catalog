package io.github.trysac.hex_product_catalog.domain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A product of the catalog.
 *
 * @param sku the SKU of the product
 * @param name the display name, 1..200 characters
 * @param price the price, at least {@code 0.01}
 * @param categoryId the category the product belongs to
 */
public record Product(Sku sku, String name, BigDecimal price, CategoryId categoryId) {

  /** The lowest accepted price. */
  public static final BigDecimal MIN_PRICE = new BigDecimal("0.01");

  /** The maximum length of a product name. */
  public static final int MAX_NAME_LENGTH = 200;

  /**
   * Validates the product invariants.
   *
   * @param sku the SKU of the product
   * @param name the display name
   * @param price the price
   * @param categoryId the category identifier
   * @throws NullPointerException when any component is null
   * @throws InvalidProductException when the name is blank or over 200 characters, or the price is
   *     below {@code 0.01}
   */
  public Product {
    Objects.requireNonNull(sku, "sku");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(price, "price");
    Objects.requireNonNull(categoryId, "categoryId");
    if (name.isBlank() || name.length() > MAX_NAME_LENGTH) {
      throw new InvalidProductException("name must be 1.." + MAX_NAME_LENGTH + " characters");
    }
    if (price.compareTo(MIN_PRICE) < 0) {
      throw new InvalidProductException("price must be at least 0.01");
    }
  }
}
