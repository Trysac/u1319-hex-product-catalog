package io.github.trysac.hex_product_catalog.adapters.inbound.web;

import io.javalin.Javalin;
import java.io.IOException;

/**
 * Runs the shared HTTP contract against the Javalin adapter.
 *
 * <p>The Javalin dependency is a plain Maven artifact, so this integration test runs locally on
 * loopback; it needs no Docker and no network beyond {@code localhost}.
 */
class JavalinContractTest extends ProductHttpContractTest {

  private Javalin app;

  @Override
  protected int startAdapter(ProductHttpApi api) throws IOException {
    app = JavalinAdapter.start(api, 0);
    return app.port();
  }

  @Override
  protected void stopAdapter() {
    if (app != null) {
      app.stop();
    }
  }

  @Override
  protected String adapterName() {
    return "javalin";
  }
}
