package io.github.trysac.hex_product_catalog.bootstrap;

import io.github.trysac.hex_product_catalog.adapters.inbound.web.JavalinAdapter;
import io.github.trysac.hex_product_catalog.adapters.inbound.web.JdkHttpServerAdapter;
import io.github.trysac.hex_product_catalog.adapters.inbound.web.ProductHttpApi;
import io.github.trysac.hex_product_catalog.adapters.outbound.InMemoryProductRepository;
import io.github.trysac.hex_product_catalog.application.AddProduct;
import io.github.trysac.hex_product_catalog.application.FindProduct;
import io.github.trysac.hex_product_catalog.application.ListCategory;
import io.github.trysac.hex_product_catalog.application.port.DomainEventPublisher;
import io.github.trysac.hex_product_catalog.application.port.ProductRepository;
import io.javalin.Javalin;
import java.io.IOException;

/**
 * Wires the layers together and starts an inbound adapter.
 *
 * <p>Only this package knows every layer; dependencies always point inward.
 */
public final class CatalogBootstrap {

  private CatalogBootstrap() {}

  /**
   * The wired use cases and repository of one catalog instance.
   *
   * @param addProduct the add use case
   * @param findProduct the find use case
   * @param listCategory the list use case
   * @param repository the product repository
   */
  public record Catalog(
      AddProduct addProduct,
      FindProduct findProduct,
      ListCategory listCategory,
      ProductRepository repository) {}

  /**
   * Wires a catalog with an in-memory repository and a no-op event publisher.
   *
   * @return the wired catalog
   */
  public static Catalog catalog() {
    InMemoryProductRepository repository = new InMemoryProductRepository();
    DomainEventPublisher publisher = event -> {};
    return new Catalog(
        new AddProduct(repository, publisher),
        new FindProduct(repository),
        new ListCategory(repository),
        repository);
  }

  /**
   * Starts the catalog behind the JDK HTTP server adapter.
   *
   * @param port the TCP port, {@code 0} picks a free port
   * @return the started adapter
   * @throws IOException when the server cannot bind the port
   */
  public static JdkHttpServerAdapter startJdkServer(int port) throws IOException {
    Catalog catalog = catalog();
    return JdkHttpServerAdapter.start(api(catalog), port);
  }

  /**
   * Starts the catalog behind the Javalin adapter.
   *
   * @param port the TCP port, {@code 0} picks a free port
   * @return the started Javalin app
   */
  public static Javalin startJavalinServer(int port) {
    Catalog catalog = catalog();
    return JavalinAdapter.start(api(catalog), port);
  }

  private static ProductHttpApi api(Catalog catalog) {
    return new ProductHttpApi(catalog.addProduct(), catalog.findProduct());
  }
}
