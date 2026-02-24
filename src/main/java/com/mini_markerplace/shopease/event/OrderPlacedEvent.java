package com.mini_markerplace.shopease.event;

import com.mini_markerplace.shopease.entity.Order;
import org.springframework.context.ApplicationEvent;

/**
 * Domain event published after an {@link Order} has been successfully persisted.
 * Listeners can react to this event to perform side-effects such as
 * stock decrement or audit logging without coupling to {@code OrderService}.
 */
public class OrderPlacedEvent extends ApplicationEvent {

    private final Order order;

    public OrderPlacedEvent(Object source, Order order) {
        super(source);
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }
}
