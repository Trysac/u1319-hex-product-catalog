package io.github.trysac.hex_product_catalog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the {@link Category} aggregate, without any framework. */
class CategoryTest {

  private static final CategoryId TOOLS = new CategoryId("tools");
  private static final CategoryId GARDEN = new CategoryId("garden");

  private static Product product(String serial, CategoryId categoryId) {
    return new Product(
        new Sku("ABC-" + String.format("%04d", Integer.parseInt(serial))),
        "Product " + serial,
        new BigDecimal("1.00"),
        categoryId);
  }

  @Test
  void addsProductsAndRaisesEvents() {
    Category category = new Category(TOOLS, "Tools");
    category.add(product("1", TOOLS));
    List<DomainEvent> events = category.drainEvents();
    assertEquals(1, events.size());
    ProductAdded added = (ProductAdded) events.get(0);
    assertEquals("ABC-0001", added.sku().value());
    assertEquals("tools", added.categoryId().value());
    assertEquals(List.of(), category.drainEvents());
  }

  @Test
  void rejectsProductOfAnotherCategory() {
    Category category = new Category(TOOLS, "Tools");
    InvalidProductException error =
        assertThrows(InvalidProductException.class, () -> category.add(product("1", GARDEN)));
    assertEquals("product belongs to another category", error.getMessage());
  }

  @Test
  void rejectsThe501stProduct() {
    Category category = new Category(TOOLS, "Tools");
    for (int i = 1; i <= 500; i++) {
      category.add(product(Integer.toString(i), TOOLS));
    }
    assertEquals(500, category.products().size());
    CategoryFullException error =
        assertThrows(CategoryFullException.class, () -> category.add(product("501", TOOLS)));
    assertEquals("category tools is full", error.getMessage());
    assertEquals("category_full", error.code());
  }

  @Test
  void rejectsInvalidNames() {
    assertThrows(InvalidProductException.class, () -> new Category(TOOLS, ""));
    assertThrows(InvalidProductException.class, () -> new Category(TOOLS, "x".repeat(201)));
    assertThrows(NullPointerException.class, () -> new Category(null, "Tools"));
    assertThrows(NullPointerException.class, () -> new Category(TOOLS, null));
    assertThrows(NullPointerException.class, () -> new Category(TOOLS, "Tools").add(null));
  }

  @Test
  void productsViewIsUnmodifiable() {
    Category category = new Category(TOOLS, "Tools");
    category.add(product("1", TOOLS));
    assertThrows(
        UnsupportedOperationException.class, () -> category.products().add(product("2", TOOLS)));
    assertEquals("Tools", category.name());
    assertEquals("tools", category.id().value());
  }
}
