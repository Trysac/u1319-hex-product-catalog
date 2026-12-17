package io.github.trysac.hex_product_catalog.adapters.inbound.web;

import java.io.IOException;

/** Runs the shared HTTP contract against the JDK {@code HttpServer} adapter. */
class JdkHttpServerContractTest extends ProductHttpContractTest {

  private JdkHttpServerAdapter adapter;

  @Override
  protected int startAdapter(ProductHttpApi api) throws IOException {
    adapter = JdkHttpServerAdapter.start(api, 0);
    return adapter.port();
  }

  @Override
  protected void stopAdapter() {
    if (adapter != null) {
      adapter.close();
    }
  }

  @Override
  protected String adapterName() {
    return "jdk-http-server";
  }
}
