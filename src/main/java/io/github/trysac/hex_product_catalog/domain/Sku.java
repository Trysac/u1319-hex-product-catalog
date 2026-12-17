package io.github.trysac.hex_product_catalog.domain;

import java.util.regex.Pattern;

/**
 * Stock-keeping unit of a product.
 *
 * @param value the SKU text, matching {@code [A-Z]{3}-[0-9]{4}}
 */
public record Sku(String value) {

  /** The exact pattern every SKU must match. */
  public static final Pattern PATTERN = Pattern.compile("[A-Z]{3}-[0-9]{4}");

  /**
   * Validates the SKU text.
   *
   * @param value the SKU text
   * @throws NullPointerException when {@code value} is null
   * @throws InvalidProductException when {@code value} does not match {@code [A-Z]{3}-[0-9]{4}}
   */
  public Sku {
    if (value == null) {
      throw new NullPointerException("value must not be null");
    }
    if (!PATTERN.matcher(value).matches()) {
      throw new InvalidProductException("sku must match [A-Z]{3}-[0-9]{4}");
    }
  }
}
