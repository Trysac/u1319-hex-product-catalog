package io.github.trysac.hex_product_catalog.domain;

import java.util.Objects;

/**
 * Identifier of a category.
 *
 * @param value the category identifier text
 */
public record CategoryId(String value) {

  /** The maximum length of a category identifier. */
  public static final int MAX_LENGTH = 64;

  /**
   * Validates the identifier.
   *
   * @param value the category identifier text
   * @throws NullPointerException when {@code value} is null
   * @throws InvalidProductException when {@code value} is blank or longer than 64 characters
   */
  public CategoryId {
    if (value == null) {
      throw new NullPointerException("value must not be null");
    }
    if (value.isBlank() || value.length() > MAX_LENGTH) {
      throw new InvalidProductException("categoryId must be 1.." + MAX_LENGTH + " characters");
    }
  }

  /**
   * Parses a category identifier, mapping a null input to an empty result.
   *
   * @param value the raw text, may be null
   * @return the identifier, or empty when the text is null
   * @throws InvalidProductException when the text is not a valid identifier
   */
  public static CategoryId parse(String value) {
    if (value == null) {
      return null;
    }
    return new CategoryId(value);
  }

  /**
   * Validates the identifier without throwing on null.
   *
   * @param value the raw text, may be null
   * @return true when the text is a valid identifier
   */
  public static boolean isValid(String value) {
    if (value == null || value.isBlank() || value.length() > MAX_LENGTH) {
      return false;
    }
    return true;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof CategoryId that && Objects.equals(value, that.value);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(value);
  }
}
