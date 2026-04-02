package com.mini_markerplace.shopease.event;

import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.OrderItem;
import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stock decrement was moved atomically into {@code OrderService.placeOrder()} with
 * a pessimistic write lock (P0-3 fix). The listener now only logs the event.
 */
@ExtendWith(MockitoExtension.class)
class StockUpdateListenerTest {

    @InjectMocks
    private StockUpdateListener listener;

    @Test
    void onOrderPlaced_doesNotModifyStock() {
        // Stock decrement is now done in OrderService.placeOrder() — listener is log-only
        Product product = new Product();
        product.setId(1L);
        product.setName("Widget");
        product.setStock(47); // already decremented by placeOrder()
        product.setAvailable(true);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(3);
        item.setUnitPrice(new BigDecimal("100.00"));

        User buyer = new User();
        buyer.setUsername("buyer1");

        Order order = new Order();
        order.setId(1L);
        order.setBuyer(buyer);
        order.setTotalAmount(new BigDecimal("300.00"));
        order.getItems().add(item);

        OrderPlacedEvent event = new OrderPlacedEvent(this, order);

        // Act — should not throw, not modify stock
        listener.onOrderPlaced(event);

        // Assert — stock unchanged (decrement already happened in OrderService)
        assertEquals(47, product.getStock());
        assertTrue(product.isAvailable());
    }

    @Test
    void onOrderPlaced_handlesEmptyItemList() {
        User buyer = new User();
        buyer.setUsername("buyer1");

        Order order = new Order();
        order.setId(2L);
        order.setBuyer(buyer);
        order.setTotalAmount(BigDecimal.ZERO);
        // no items

        OrderPlacedEvent event = new OrderPlacedEvent(this, order);

        // Should not throw on empty items list
        assertDoesNotThrow(() -> listener.onOrderPlaced(event));
    }
}
