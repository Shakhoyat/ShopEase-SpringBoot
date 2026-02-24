package com.mini_markerplace.shopease.event;

import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Observer that decrements product stock when an order is placed.
 * Subscribes to {@link OrderPlacedEvent} via Spring's event mechanism —
 * completely decoupled from {@code OrderService}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class StockUpdateListener {

    private final ProductRepository productRepo;

    @EventListener
    @Transactional
    public void onOrderPlaced(OrderPlacedEvent event) {
        event.getOrder().getItems().forEach(item -> {
            Product product = item.getProduct();
            int newStock = product.getStock() - item.getQuantity();
            product.setStock(newStock);
            if (newStock <= 0) {
                product.setAvailable(false);
            }
            productRepo.save(product);
            log.info("Stock updated for product '{}': new stock = {}", product.getName(), newStock);
        });
    }
}
