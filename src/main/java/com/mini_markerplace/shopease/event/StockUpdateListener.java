package com.mini_markerplace.shopease.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer that logs stock changes when an order is placed.
 * Stock decrement is now handled atomically inside {@code OrderService.placeOrder()}
 * using a pessimistic write lock, eliminating the TOCTOU race condition.
 */
@Component
@Slf4j
public class StockUpdateListener {

    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        event.getOrder().getItems().forEach(item ->
            log.info("Order #{}: product '{}' qty={} — stock updated atomically in placeOrder()",
                    event.getOrder().getId(), item.getProduct().getName(), item.getQuantity())
        );
    }
}
