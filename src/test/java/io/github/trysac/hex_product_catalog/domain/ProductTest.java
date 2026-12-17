package io.github.trysac.hex_product_catalog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests of the {@link Product} aggregate, without any framework. */
class ProductTest {

  private static final CategoryId TOOLS = new CategoryId("tools");

  static Stream<String> invalidSkus() {
    return Stream.of("abc-1234", "ABC-123", "ABCD-1234", "ABC-12345", "ABC_1234", "");
  }

  @Test
  void createsAValidProduct() {
    Product product =
        new Product(new Sku("ABC-1234"), "Cordless drill", new BigDecimal("9.99"), TOOLS);
    assertEquals("ABC-1234", product.sku().value());
    assertEquals(new BigDecimal("9.99"), product.price());
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "0.00", "0.009", "-1.50"})
  void rejectsPriceBelow001(String price) {
    InvalidProductException error =
        assertThrows(
            InvalidProductException.class,
            () -> new Product(new Sku("ABC-1234"), "Cordless drill", new BigDecimal(price), TOOLS));
    assertEquals("price must be at least 0.01", error.getMessage());
    assertEquals("invalid_product", error.code());
  }

  @ParameterizedTest
  @MethodSource("invalidSkus")
  void rejectsSkuNotMatchingPattern(String sku) {
    InvalidProductException error =
        assertThrows(
            InvalidProductException.class,
            () -> new Product(new Sku(sku), "Cordless drill", new BigDecimal("9.99"), TOOLS));
    assertEquals("sku must match [A-Z]{3}-[0-9]{4}", error.getMessage());
  }

  @Test
  void rejectsBlankName() {
    assertThrows(
        InvalidProductException.class,
        () -> new Product(new Sku("ABC-1234"), "   ", new BigDecimal("9.99"), TOOLS));
  }

  @Test
  void rejectsOverlongName() {
    assertThrows(
        InvalidProductException.class,
        () -> new Product(new Sku("ABC-1234"), "x".repeat(201), new BigDecimal("9.99"), TOOLS));
  }

  @Test
  void rejectsNullComponents() {
    assertThrows(
        NullPointerException.class,
        () -> new Product(null, "Cordless drill", new BigDecimal("9.99"), TOOLS));
    assertThrows(
        NullPointerException.class,
        () -> new Product(new Sku("ABC-1234"), null, new BigDecimal("9.99"), TOOLS));
    assertThrows(
        NullPointerException.class,
        () -> new Product(new Sku("ABC-1234"), "Cordless drill", null, TOOLS));
    assertThrows(
        NullPointerException.class,
        () -> new Product(new Sku("ABC-1234"), "Cordless drill", new BigDecimal("9.99"), null));
  }

  @Test
  void categoryIdValidates() {
    assertThrows(InvalidProductException.class, () -> new CategoryId(""));
    assertThrows(InvalidProductException.class, () -> new CategoryId("x".repeat(65)));
    assertEquals("tools", CategoryId.parse("tools").value());
    assertEquals(null, CategoryId.parse(null));
    assertEquals(false, CategoryId.isValid(""));
    assertEquals(true, CategoryId.isValid("tools"));
    assertEquals(false, CategoryId.isValid(null));
  }
}
