package io.github.trysac.hex_product_catalog.adapters.inbound.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/** Inbound adapter that serves the catalog over the JDK's built-in {@link HttpServer}. */
public final class JdkHttpServerAdapter implements AutoCloseable {

  private final HttpServer server;

  private JdkHttpServerAdapter(HttpServer server) {
    this.server = server;
  }

  /**
   * Starts the HTTP server.
   *
   * @param api the shared HTTP semantics
   * @param port the TCP port, {@code 0} picks a free port
   * @return the started adapter
   * @throws IOException when the server cannot bind the port
   * @throws NullPointerException when {@code api} is null
   */
  public static JdkHttpServerAdapter start(ProductHttpApi api, int port) throws IOException {
    if (api == null) {
      throw new NullPointerException("api must not be null");
    }
    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
    server.createContext("/products", exchange -> handle(api, exchange));
    server.start();
    return new JdkHttpServerAdapter(server);
  }

  /**
   * Returns the bound port.
   *
   * @return the TCP port
   */
  public int port() {
    return server.getAddress().getPort();
  }

  /** Stops the server. */
  @Override
  public void close() {
    server.stop(0);
  }

  private static void handle(ProductHttpApi api, HttpExchange exchange) throws IOException {
    try {
      String path = exchange.getRequestURI().getPath();
      ProductHttpApi.Response response;
      if ("/products".equals(path)) {
        response =
            "POST".equals(exchange.getRequestMethod())
                ? api.post(readBody(exchange))
                : new ProductHttpApi.Response(405, "{\"error\":\"method not allowed\"}");
      } else if (path.startsWith("/products/")) {
        String sku = path.substring("/products/".length());
        response =
            "GET".equals(exchange.getRequestMethod())
                ? api.get(sku)
                : new ProductHttpApi.Response(405, "{\"error\":\"method not allowed\"}");
      } else {
        response = new ProductHttpApi.Response(404, "{\"error\":\"not found\"}");
      }
      respond(exchange, response);
    } catch (RuntimeException e) {
      respond(exchange, new ProductHttpApi.Response(400, "{\"error\":\"bad request\"}"));
    }
  }

  private static String readBody(HttpExchange exchange) throws IOException {
    byte[] bytes = exchange.getRequestBody().readNBytes(ProductHttpApi.MAX_BODY_BYTES + 1);
    if (bytes.length > ProductHttpApi.MAX_BODY_BYTES) {
      return null;
    }
    return new String(bytes, StandardCharsets.UTF_8);
  }

  private static void respond(HttpExchange exchange, ProductHttpApi.Response response)
      throws IOException {
    byte[] bytes = response.body().getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json");
    exchange.sendResponseHeaders(response.status(), bytes.length);
    try (var out = exchange.getResponseBody()) {
      out.write(bytes);
    }
    exchange.close();
  }

  /**
   * Wraps an unexpected I/O failure of the handler.
   *
   * @param e the cause
   * @return the unchecked wrapper
   */
  static UncheckedIOException unchecked(IOException e) {
    return new UncheckedIOException(e);
  }
}
