package com.mini_markerplace.shopease.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer that logs an audit trail entry when an order is placed.
 * Subscribes to {@link OrderPlacedEvent} via Spring's event mechanism.
 */
@Component
@Slf4j
public class AuditLogListener {

    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("AUDIT — Order #{} placed by buyer '{}' | total: {} | items: {}",
                event.getOrder().getId(),
                event.getOrder().getBuyer().getUsername(),
                event.getOrder().getTotalAmount(),
                event.getOrder().getItems().size());
    }
}
