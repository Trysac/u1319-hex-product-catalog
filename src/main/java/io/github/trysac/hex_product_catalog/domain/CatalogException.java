package io.github.trysac.hex_product_catalog.domain;

/**
 * Base error of this library with a stable machine-readable code.
 *
 * <p>Messages never contain secrets and quote at most 200 characters of input.
 */
public abstract class CatalogException extends IllegalArgumentException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates a new exception.
   *
   * @param message the human-readable message
   */
  protected CatalogException(String message) {
    super(message);
  }

  /**
   * Returns the stable machine-readable code of this error family.
   *
   * @return the error code
   */
  public abstract String code();
}
