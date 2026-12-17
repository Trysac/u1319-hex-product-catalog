package io.github.trysac.hex_product_catalog.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_product_catalog.adapters.inbound.web.JdkHttpServerAdapter;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.Sku;
import io.javalin.Javalin;
import java.io.IOException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Tests of the bootstrap wiring. */
class CatalogBootstrapTest {

  @Test
  void catalogWiresEveryUseCase() {
    CatalogBootstrap.Catalog catalog = CatalogBootstrap.catalog();
    catalog
        .addProduct()
        .handle(
            new io.github.trysac.hex_product_catalog.application.AddProduct.Command(
                new Sku("ABC-1234"),
                "Cordless drill",
                new BigDecimal("9.99"),
                new CategoryId("tools")));
    assertEquals(
        "ABC-1234", catalog.findProduct().handle(new Sku("ABC-1234")).orElseThrow().sku().value());
    assertEquals(1, catalog.listCategory().handle(new CategoryId("tools")).size());
    assertTrue(
        catalog.repository()
            instanceof
            io.github.trysac.hex_product_catalog.adapters.outbound.InMemoryProductRepository);
  }

  @Test
  void startsBothAdaptersOnFreePorts() throws Exception {
    JdkHttpServerAdapter jdk = CatalogBootstrap.startJdkServer(0);
    Javalin javalin = CatalogBootstrap.startJavalinServer(0);
    try {
      assertTrue(jdk.port() > 0);
      assertEquals(0, javalin.port() == 0 ? 1 : 0);
      assertTrue(javalin.port() > 0);
    } finally {
      jdk.close();
      javalin.stop();
    }
    assertThrows(IOException.class, CatalogBootstrapTest::failToStart);
  }

  private static void failToStart() throws java.io.IOException {
    // Binding a port twice is refused by the OS; force an IOException path.
    try (JdkHttpServerAdapter first = CatalogBootstrap.startJdkServer(0)) {
      CatalogBootstrap.startJdkServer(first.port());
    }
  }
}
