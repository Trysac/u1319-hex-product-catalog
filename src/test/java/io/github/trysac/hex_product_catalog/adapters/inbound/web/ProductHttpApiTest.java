package io.github.trysac.hex_product_catalog.adapters.inbound.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.trysac.hex_product_catalog.adapters.outbound.InMemoryProductRepository;
import io.github.trysac.hex_product_catalog.application.AddProduct;
import io.github.trysac.hex_product_catalog.application.FindProduct;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Unit tests of the framework-free HTTP semantics. */
class ProductHttpApiTest {

  private static ProductHttpApi api() {
    return new ProductHttpApi(
        new AddProduct(new InMemoryProductRepository(), event -> {}),
        new FindProduct(new InMemoryProductRepository()));
  }

  @Test
  void getReturns200Or404() {
    InMemoryProductRepository repository = new InMemoryProductRepository();
    ProductHttpApi api =
        new ProductHttpApi(new AddProduct(repository, event -> {}), new FindProduct(repository));
    api.post(
        "{\"sku\":\"ABC-1234\",\"name\":\"Cordless drill\",\"price\":9.99,\"categoryId\":\"tools\"}");
    assertEquals(200, api.get("ABC-1234").status());
    assertEquals(404, api.get("ZZZ-9999").status());
    assertEquals(404, api.get("abc-1234").status());
    assertEquals("{\"error\":\"product not found\"}", api.get("ZZZ-9999").body());
  }

  @Test
  void postReturns201Or400() {
    ProductHttpApi api = api();
    ProductHttpApi.Response created =
        api.post(
            "{\"sku\":\"ABC-1234\",\"name\":\"Cordless drill\",\"price\":9.99,\"categoryId\":\"tools\"}");
    assertEquals(201, created.status());
    assertEquals(
        "{\"sku\":\"ABC-1234\",\"name\":\"Cordless drill\",\"price\":9.99,\"categoryId\":\"tools\"}",
        created.body());
    assertEquals(
        400,
        api.post("{\"sku\":\"ABC-123\",\"name\":\"X\",\"price\":1,\"categoryId\":\"tools\"}")
            .status());
    assertEquals(
        400,
        api.post("{\"sku\":\"ABC-1234\",\"name\":\"X\",\"price\":0.001,\"categoryId\":\"tools\"}")
            .status());
    assertEquals(400, api.post("not json").status());
    assertEquals(400, api.post("{}").status());
    assertEquals(400, api.post(null).status());
    assertEquals(400, api.post("x".repeat(5000)).status());
  }

  @Test
  void escapesJsonBodies() {
    ProductHttpApi api = api();
    ProductHttpApi.Response created =
        api.post(
            "{\"sku\":\"ABC-1234\",\"name\":\"A\ttab \\ slash\",\"price\":1.00,\"categoryId\":\"tools\"}");
    assertEquals(201, created.status());
    assertEquals(true, created.body().contains("A\\ttab \\\\ slash"));
  }

  @Test
  void rejectsNullUseCases() {
    AddProduct add = new AddProduct(new InMemoryProductRepository(), event -> {});
    FindProduct find = new FindProduct(new InMemoryProductRepository());
    assertThrowsNpe(() -> new ProductHttpApi(null, find));
    assertThrowsNpe(() -> new ProductHttpApi(add, null));
  }

  private static void assertThrowsNpe(Runnable action) {
    try {
      action.run();
      throw new AssertionError("expected NullPointerException");
    } catch (NullPointerException expected) {
      // expected
    }
  }

  static {
    // Keep the imports of the domain used above meaningful for the compiler.
    Sku unused = new Sku("ABC-1234");
    CategoryId unusedId = new CategoryId("tools");
    BigDecimal unusedPrice = new BigDecimal("9.99");
    assert unused != null && unusedId != null && unusedPrice != null;
  }
}
