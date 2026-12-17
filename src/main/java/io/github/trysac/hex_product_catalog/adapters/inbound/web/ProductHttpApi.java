package io.github.trysac.hex_product_catalog.adapters.inbound.web;

import io.github.trysac.hex_product_catalog.application.AddProduct;
import io.github.trysac.hex_product_catalog.application.FindProduct;
import io.github.trysac.hex_product_catalog.domain.CategoryId;
import io.github.trysac.hex_product_catalog.domain.InvalidProductException;
import io.github.trysac.hex_product_catalog.domain.Product;
import io.github.trysac.hex_product_catalog.domain.Sku;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Framework-free HTTP semantics of the catalog, shared by every inbound HTTP adapter.
 *
 * <p>Serves {@code GET /products/{sku}} with {@code 200} or {@code 404} and {@code POST /products}
 * with {@code 201} or {@code 400}.
 */
public final class ProductHttpApi {

  /** The maximum accepted request body in bytes. */
  public static final int MAX_BODY_BYTES = 4096;

  private static final Pattern SKU_FIELD = Pattern.compile("\"sku\"\\s*:\\s*\"([^\"]*)\"");
  private static final Pattern NAME_FIELD = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]*)\"");
  private static final Pattern CATEGORY_FIELD =
      Pattern.compile("\"categoryId\"\\s*:\\s*\"([^\"]*)\"");
  private static final Pattern PRICE_FIELD =
      Pattern.compile("\"price\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");

  private final AddProduct addProduct;
  private final FindProduct findProduct;

  /**
   * Creates the shared HTTP semantics.
   *
   * @param addProduct the add use case
   * @param findProduct the find use case
   * @throws NullPointerException when a use case is null
   */
  public ProductHttpApi(AddProduct addProduct, FindProduct findProduct) {
    this.addProduct = Objects.requireNonNull(addProduct, "addProduct");
    this.findProduct = Objects.requireNonNull(findProduct, "findProduct");
  }

  /**
   * Handles {@code GET /products/{sku}}.
   *
   * @param rawSku the SKU path segment
   * @return the HTTP response, {@code 200} or {@code 404}
   */
  public Response get(String rawSku) {
    try {
      return findProduct
          .handle(new Sku(rawSku))
          .<Response>map(p -> new Response(200, json(p)))
          .orElseGet(() -> new Response(404, error("product not found")));
    } catch (InvalidProductException e) {
      return new Response(404, error("product not found"));
    }
  }

  /**
   * Handles {@code POST /products}.
   *
   * @param body the JSON request body, or null when oversized or absent
   * @return the HTTP response, {@code 201} or {@code 400}
   */
  public Response post(String body) {
    if (body == null || body.length() > MAX_BODY_BYTES) {
      return new Response(400, error("body exceeds " + MAX_BODY_BYTES + " bytes"));
    }
    try {
      AddProduct.Command command = parse(body);
      Product saved = addProduct.handle(command);
      return new Response(201, json(saved));
    } catch (InvalidProductException e) {
      return new Response(400, error(e.getMessage()));
    } catch (IllegalArgumentException e) {
      return new Response(400, error("malformed body"));
    }
  }

  /**
   * The HTTP response of an endpoint.
   *
   * @param status the HTTP status code
   * @param body the JSON body
   */
  public record Response(int status, String body) {}

  private AddProduct.Command parse(String body) {
    String trimmed = body.strip();
    if (!trimmed.startsWith("{")) {
      throw new IllegalArgumentException("malformed body");
    }
    Matcher sku = SKU_FIELD.matcher(trimmed);
    Matcher name = NAME_FIELD.matcher(trimmed);
    Matcher category = CATEGORY_FIELD.matcher(trimmed);
    Matcher price = PRICE_FIELD.matcher(trimmed);
    if (!sku.find() || !name.find() || !category.find() || !price.find()) {
      throw new IllegalArgumentException("malformed body");
    }
    return new AddProduct.Command(
        new Sku(sku.group(1)),
        name.group(1),
        new BigDecimal(price.group(1)),
        new CategoryId(category.group(1)));
  }

  private static String json(Product product) {
    return "{\"sku\":\""
        + product.sku().value()
        + "\",\"name\":\""
        + escape(product.name())
        + "\",\"price\":"
        + product.price().toPlainString()
        + ",\"categoryId\":\""
        + escape(product.categoryId().value())
        + "\"}";
  }

  private static String error(String message) {
    return "{\"error\":\"" + escape(message) + "\"}";
  }

  private static String escape(String text) {
    StringBuilder out = new StringBuilder(text.length());
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      switch (c) {
        case '"' -> out.append("\\\"");
        case '\\' -> out.append("\\\\");
        case '\n' -> out.append("\\n");
        case '\r' -> out.append("\\r");
        case '\t' -> out.append("\\t");
        default -> {
          if (c < 0x20) {
            out.append(String.format("\\u%04x", (int) c));
          } else {
            out.append(c);
          }
        }
      }
    }
    return out.toString();
  }
}
