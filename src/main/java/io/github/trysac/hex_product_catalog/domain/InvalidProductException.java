package io.github.trysac.hex_product_catalog.domain;

/** Thrown when a product violates a domain invariant. */
public final class InvalidProductException extends CatalogException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates a new exception.
   *
   * @param message the human-readable message
   */
  public InvalidProductException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "invalid_product";
  }
}
