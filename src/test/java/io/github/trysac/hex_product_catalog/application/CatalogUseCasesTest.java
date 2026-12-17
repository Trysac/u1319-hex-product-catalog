package io.github.trysac.hex_product_catalog.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_product_catalog.application.port.DomainEventPublisher;
import io.github.trysac.hex_product_catalog.application.port.ProductRepository;
import io.github.trysac.hex_product_catalog.domain.CategoryFullException;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.DomainEvent;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.ProductAdded;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests of the use cases with hand-written fakes of the ports. */
class CatalogUseCasesTest {

  private static final CategoryId TOOLS = new CategoryId("tools");

  private static final class FakeRepository implements ProductRepository {
    final Map<Sku, Product> products = new HashMap<>();

    @Override
    public Product save(Product product) {
      products.put(product.sku(), product);
      return product;
    }

    @Override
    public Optional<Product> findBySku(Sku sku) {
      return Optional.ofNullable(products.get(sku));
    }

    @Override
    public List<Product> findByCategory(CategoryId categoryId) {
      return products.values().stream().filter(p -> p.categoryId().equals(categoryId)).toList();
    }

    @Override
    public long countByCategory(CategoryId categoryId) {
      return findByCategory(categoryId).size();
    }
  }

  private static final class RecordingPublisher implements DomainEventPublisher {
    final List<DomainEvent> events = new ArrayList<>();

    @Override
    public void publish(DomainEvent event) {
      events.add(event);
    }
  }

  @Test
  void addProductSavesAndPublishes() {
    FakeRepository repository = new FakeRepository();
    RecordingPublisher publisher = new RecordingPublisher();
    AddProduct addProduct = new AddProduct(repository, publisher);
    Product saved =
        addProduct.handle(
            new AddProduct.Command(
                new Sku("ABC-1234"), "Cordless drill", new BigDecimal("9.99"), TOOLS));
    assertEquals("ABC-1234", saved.sku().value());
    assertEquals(1, repository.products.size());
    ProductAdded added = (ProductAdded) publisher.events.get(0);
    assertEquals("ABC-1234", added.sku().value());
  }

  @Test
  void addProductRejectsFullCategory() {
    FakeRepository repository = new FakeRepository();
    for (int i = 1; i <= 500; i++) {
      repository.products.put(
          new Sku(String.format("ABC-%04d", i)),
          new Product(
              new Sku(String.format("ABC-%04d", i)),
              "Product " + i,
              new BigDecimal("1.00"),
              TOOLS));
    }
    AddProduct addProduct = new AddProduct(repository, event -> {});
    CategoryFullException error =
        assertThrows(
            CategoryFullException.class,
            () ->
                addProduct.handle(
                    new AddProduct.Command(
                        new Sku("ZZZ-9999"), "Extra", new BigDecimal("1.00"), TOOLS)));
    assertEquals("category tools is full", error.getMessage());
  }

  @Test
  void addProductRejectsNullCommandAndPorts() {
    FakeRepository repository = new FakeRepository();
    assertThrows(NullPointerException.class, () -> new AddProduct(null, event -> {}));
    assertThrows(NullPointerException.class, () -> new AddProduct(repository, null));
    assertThrows(
        NullPointerException.class, () -> new AddProduct(repository, event -> {}).handle(null));
  }

  @Test
  void findProductFindsAndMisses() {
    FakeRepository repository = new FakeRepository();
    new AddProduct(repository, event -> {})
        .handle(
            new AddProduct.Command(
                new Sku("ABC-1234"), "Cordless drill", new BigDecimal("9.99"), TOOLS));
    FindProduct findProduct = new FindProduct(repository);
    assertEquals("ABC-1234", findProduct.handle(new Sku("ABC-1234")).orElseThrow().sku().value());
    assertEquals(Optional.empty(), findProduct.handle(new Sku("ZZZ-9999")));
    assertThrows(NullPointerException.class, () -> new FindProduct(null));
    assertThrows(NullPointerException.class, () -> findProduct.handle(null));
  }

  @Test
  void listCategoryReturnsProductsOfOneCategory() {
    FakeRepository repository = new FakeRepository();
    AddProduct addProduct = new AddProduct(repository, event -> {});
    addProduct.handle(
        new AddProduct.Command(
            new Sku("ABC-1234"), "Cordless drill", new BigDecimal("9.99"), TOOLS));
    addProduct.handle(
        new AddProduct.Command(
            new Sku("GRD-0001"), "Hose", new BigDecimal("4.50"), new CategoryId("garden")));
    ListCategory listCategory = new ListCategory(repository);
    assertEquals(1, listCategory.handle(TOOLS).size());
    assertEquals(1, listCategory.handle(new CategoryId("garden")).size());
    assertThrows(NullPointerException.class, () -> new ListCategory(null));
    assertThrows(NullPointerException.class, () -> listCategory.handle(null));
  }
}
