package io.github.trysac.hex_product_catalog.application.port;

import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.util.List;
import java.util.Optional;

/** Outbound port that persists products. */
public interface ProductRepository {

  /**
   * Saves a product.
   *
   * @param product the product to save
   * @return the saved product
   */
  Product save(Product product);

  /**
   * Finds a product by SKU.
   *
   * @param sku the SKU to look up
   * @return the product, or empty when it does not exist
   */
  Optional<Product> findBySku(Sku sku);

  /**
   * Lists the products of a category.
   *
   * @param categoryId the category identifier
   * @return the products of the category
   */
  List<Product> findByCategory(CategoryId categoryId);

  /**
   * Counts the products of a category.
   *
   * @param categoryId the category identifier
   * @return the number of products in the category
   */
  long countByCategory(CategoryId categoryId);
}
