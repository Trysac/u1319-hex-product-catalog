package io.github.trysac.hex_product_catalog.application.port;

import io.github.trysac.hex_product_catalog.domain.DomainEvent;

/** Outbound port that publishes domain events. */
@FunctionalInterface
public interface DomainEventPublisher {

  /**
   * Publishes a domain event.
   *
   * @param event the event to publish
   */
  void publish(DomainEvent event);
}
