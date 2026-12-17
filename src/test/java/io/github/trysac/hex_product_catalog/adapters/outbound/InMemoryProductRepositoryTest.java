package io.github.trysac.hex_product_catalog.adapters.outbound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Tests of the in-memory repository adapter. */
class InMemoryProductRepositoryTest {

  /**
   * Builds a valid SKU for any serial: the pattern only allows four digits, so higher serials move
   * to the next letter prefix.
   *
   * @param serial the 1-based serial of the product
   * @return a SKU matching {@code [A-Z]{3}-[0-9]{4}}
   */
  private static Sku sku(int serial) {
    return new Sku("AB" + (char) ('A' + serial / 10_000) + String.format("-%04d", serial % 10_000));
  }

  private static Product product(int serial, String categoryId) {
    return new Product(
        sku(serial), "Product " + serial, new BigDecimal("1.00"), new CategoryId(categoryId));
  }

  @Test
  void savesAndFindsBySku() {
    InMemoryProductRepository repository = new InMemoryProductRepository();
    Product saved = repository.save(product(1, "tools"));
    assertEquals("ABA-0001", saved.sku().value());
    assertEquals("ABA-0001", repository.findBySku(sku(1)).orElseThrow().sku().value());
    assertTrue(repository.findBySku(new Sku("ZZZ-9999")).isEmpty());
  }

  @Test
  void listsAndCountsByCategory() {
    InMemoryProductRepository repository = new InMemoryProductRepository();
    repository.save(product(1, "tools"));
    repository.save(product(2, "tools"));
    repository.save(product(3, "garden"));
    assertEquals(2, repository.findByCategory(new CategoryId("tools")).size());
    assertEquals(1, repository.countByCategory(new CategoryId("garden")));
    assertEquals(0, repository.countByCategory(new CategoryId("kitchen")));
  }

  @Test
  void evictsTheOldestEntryAtCapacity() {
    InMemoryProductRepository repository = new InMemoryProductRepository();
    for (int i = 1; i <= InMemoryProductRepository.MAX_ENTRIES; i++) {
      repository.save(product(i, "tools"));
    }
    assertEquals(
        InMemoryProductRepository.MAX_ENTRIES, repository.countByCategory(new CategoryId("tools")));
    assertTrue(repository.findBySku(sku(1)).isPresent());
    repository.save(product(InMemoryProductRepository.MAX_ENTRIES + 1, "tools"));
    assertTrue(repository.findBySku(sku(1)).isEmpty());
    assertTrue(repository.findBySku(sku(InMemoryProductRepository.MAX_ENTRIES + 1)).isPresent());
    assertEquals(
        InMemoryProductRepository.MAX_ENTRIES, repository.countByCategory(new CategoryId("tools")));
  }

  @Test
  void overwritesWithoutGrowing() {
    InMemoryProductRepository repository = new InMemoryProductRepository();
    repository.save(product(1, "tools"));
    repository.save(product(1, "tools"));
    assertEquals(1, repository.countByCategory(new CategoryId("tools")));
    assertThrows(NullPointerException.class, () -> repository.save(null));
  }
}
