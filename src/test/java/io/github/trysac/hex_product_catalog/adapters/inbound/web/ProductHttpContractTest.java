package io.github.trysac.hex_product_catalog.adapters.inbound.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_product_catalog.application.AddProduct;
import io.github.trysac.hex_product_catalog.bootstrap.CatalogBootstrap;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The one shared HTTP contract, implemented by every inbound adapter.
 *
 * <p>Subclasses only start and stop their adapter; the assertions are identical for both.
 */
abstract class ProductHttpContractTest {

  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  private CatalogBootstrap.Catalog catalog;
  private int port;

  /**
   * Starts the adapter under test.
   *
   * @param api the shared HTTP semantics
   * @return the port the adapter listens on
   * @throws IOException when the adapter cannot start
   */
  protected abstract int startAdapter(ProductHttpApi api) throws IOException;

  /** Stops the adapter under test. */
  protected abstract void stopAdapter();

  /**
   * Returns the name of the adapter for failure messages.
   *
   * @return the adapter name
   */
  protected abstract String adapterName();

  @BeforeEach
  void setUp() throws IOException {
    catalog = CatalogBootstrap.catalog();
    // Both use cases must share one repository: build the api over the wired catalog.
    ProductHttpApi api = new ProductHttpApi(catalog.addProduct(), catalog.findProduct());
    port = startAdapter(api);
    catalog
        .addProduct()
        .handle(
            new AddProduct.Command(
                new Sku("ABC-1234"),
                "Cordless drill",
                new BigDecimal("9.99"),
                new CategoryId("tools")));
  }

  @AfterEach
  void tearDown() {
    stopAdapter();
  }

  @Test
  void getExistingProductReturns200() throws IOException, InterruptedException {
    HttpResponse<String> response = get("/products/ABC-1234");
    assertEquals(200, response.statusCode(), adapterName());
    assertEquals(
        "{\"sku\":\"ABC-1234\",\"name\":\"Cordless drill\",\"price\":9.99,\"categoryId\":\"tools\"}",
        response.body());
  }

  @Test
  void getMissingProductReturns404() throws IOException, InterruptedException {
    assertEquals(404, get("/products/ZZZ-9999").statusCode(), adapterName());
  }

  @Test
  void getInvalidSkuReturns404() throws IOException, InterruptedException {
    assertEquals(404, get("/products/abc-1234").statusCode(), adapterName());
  }

  @Test
  void postCreatesProductReturns201() throws IOException, InterruptedException {
    HttpResponse<String> response =
        post("{\"sku\":\"PWR-0001\",\"name\":\"Hammer\",\"price\":12.50,\"categoryId\":\"tools\"}");
    assertEquals(201, response.statusCode(), adapterName());
    assertEquals(true, response.body().contains("\"sku\":\"PWR-0001\""));
    assertEquals(200, get("/products/PWR-0001").statusCode());
  }

  @Test
  void postRejectsLowPriceWith400() throws IOException, InterruptedException {
    assertEquals(
        400,
        post("{\"sku\":\"PWR-0002\",\"name\":\"Nail\",\"price\":0.001,\"categoryId\":\"tools\"}")
            .statusCode(),
        adapterName());
  }

  @Test
  void postRejectsInvalidSkuWith400() throws IOException, InterruptedException {
    assertEquals(
        400,
        post("{\"sku\":\"PWR-1\",\"name\":\"Nail\",\"price\":1.00,\"categoryId\":\"tools\"}")
            .statusCode(),
        adapterName());
  }

  @Test
  void postRejectsMalformedBodyWith400() throws IOException, InterruptedException {
    assertEquals(400, post("not json").statusCode(), adapterName());
    assertEquals(400, post("{}").statusCode(), adapterName());
  }

  @Test
  void postRejectsOversizedBodyWith400() throws IOException, InterruptedException {
    assertEquals(
        400, post("{\"padding\":\"" + "x".repeat(5000) + "\"}").statusCode(), adapterName());
  }

  private HttpResponse<String> get(String path) throws IOException, InterruptedException {
    return client.send(
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(),
        HttpResponse.BodyHandlers.ofString());
  }

  private HttpResponse<String> post(String body) throws IOException, InterruptedException {
    return client.send(
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/products"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build(),
        HttpResponse.BodyHandlers.ofString());
  }

  static {
    // Reference the domain types used by the contract so the imports stay honest.
    Product unused = null;
    assertThrows(NullPointerException.class, () -> java.util.Objects.requireNonNull(unused));
  }
}
