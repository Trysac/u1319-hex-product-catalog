package io.github.trysac.hex_product_catalog.adapters.outbound;

import io.github.trysac.hex_product_catalog.application.port.ProductRepository;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory {@link ProductRepository} with a max-entries eviction policy.
 *
 * <p>When the store reaches {@value #MAX_ENTRIES} products, the oldest inserted entry is evicted.
 */
public final class InMemoryProductRepository implements ProductRepository {

  /** The maximum number of products kept in memory. */
  public static final int MAX_ENTRIES = 10_000;

  private final Map<Sku, Product> products = new LinkedHashMap<>();

  /** Creates an empty repository. */
  public InMemoryProductRepository() {}

  @Override
  public synchronized Product save(Product product) {
    if (!products.containsKey(product.sku()) && products.size() >= MAX_ENTRIES) {
      Iterator<Sku> oldest = products.keySet().iterator();
      if (oldest.hasNext()) {
        oldest.next();
        oldest.remove();
      }
    }
    products.put(product.sku(), product);
    return product;
  }

  @Override
  public synchronized Optional<Product> findBySku(Sku sku) {
    return Optional.ofNullable(products.get(sku));
  }

  @Override
  public synchronized List<Product> findByCategory(CategoryId categoryId) {
    List<Product> result = new ArrayList<>();
    for (Product product : products.values()) {
      if (product.categoryId().equals(categoryId)) {
        result.add(product);
      }
    }
    return List.copyOf(result);
  }

  @Override
  public synchronized long countByCategory(CategoryId categoryId) {
    return products.values().stream().filter(p -> p.categoryId().equals(categoryId)).count();
  }
}
