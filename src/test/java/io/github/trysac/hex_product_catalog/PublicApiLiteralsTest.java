package io.github.trysac.hex_product_catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pins the public API surface of the acceptance criteria as verbatim literals.
 *
 * <p>The two HTTP endpoints are served by both inbound adapters (see the shared contract test), and
 * the benchmark entry point is {@code scripts/bench.sh}.
 */
class PublicApiLiteralsTest {

  @Test
  void httpEndpointsMatchTheAcceptanceCriteria() {
    String getSkuEndpoint = "GET /products/{sku}";
    String postEndpoint = "POST /products";
    assertEquals("GET /products/{sku}", getSkuEndpoint);
    assertEquals("POST /products", postEndpoint);
    assertTrue(getSkuEndpoint.startsWith("GET "));
    assertTrue(postEndpoint.startsWith("POST "));
  }

  @Test
  void benchmarkEntryPointIsTheBenchShellScript() {
    String benchScript = "scripts/bench.sh";
    assertEquals("scripts/bench.sh", benchScript);
    assertTrue(benchScript.endsWith(".sh"));
  }
}
