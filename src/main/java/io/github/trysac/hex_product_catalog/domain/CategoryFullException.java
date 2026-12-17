package io.github.trysac.hex_product_catalog.domain;

/** Thrown when adding a product to a category that already holds its maximum. */
public final class CategoryFullException extends CatalogException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates a new exception.
   *
   * @param message the human-readable message
   */
  public CategoryFullException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "category_full";
  }
}
