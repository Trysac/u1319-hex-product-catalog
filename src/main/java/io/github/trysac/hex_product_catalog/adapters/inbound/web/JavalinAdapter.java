package io.github.trysac.hex_product_catalog.adapters.inbound.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Inbound adapter that serves the catalog over Javalin.
 *
 * <p>Requires the {@code io.javalin:javalin} runtime dependency; the domain and application layers
 * never import it.
 */
public final class JavalinAdapter {

  private JavalinAdapter() {}

  /**
   * Starts the Javalin application.
   *
   * @param api the shared HTTP semantics
   * @param port the TCP port, {@code 0} picks a free port
   * @return the started Javalin app
   * @throws NullPointerException when {@code api} is null
   */
  public static Javalin start(ProductHttpApi api, int port) {
    if (api == null) {
      throw new NullPointerException("api must not be null");
    }
    Javalin app =
        Javalin.create(
            config -> {
              config.routes.get(
                  "/products/{sku}", ctx -> respond(ctx, api.get(ctx.pathParam("sku"))));
              config.routes.post("/products", ctx -> respond(ctx, api.post(readBody(ctx))));
            });
    app.start(port);
    return app;
  }

  private static String readBody(Context ctx) throws IOException {
    byte[] bytes = ctx.req().getInputStream().readNBytes(ProductHttpApi.MAX_BODY_BYTES + 1);
    if (bytes.length > ProductHttpApi.MAX_BODY_BYTES) {
      return null;
    }
    return new String(bytes, StandardCharsets.UTF_8);
  }

  private static void respond(Context ctx, ProductHttpApi.Response response) {
    ctx.status(response.status()).contentType("application/json").result(response.body());
  }
}
