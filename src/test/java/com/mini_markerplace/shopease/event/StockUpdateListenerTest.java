package com.mini_markerplace.shopease.event;

import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.OrderItem;
import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockUpdateListenerTest {

    @Mock
    private ProductRepository productRepo;

    @InjectMocks
    private StockUpdateListener listener;

    @Test
    void onOrderPlaced_decrementsStockByOrderedQuantity() {
        // Arrange
        Product product = new Product();
        product.setId(1L);
        product.setName("Widget");
        product.setStock(50);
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

        // Act
        listener.onOrderPlaced(event);

        // Assert
        assertEquals(47, product.getStock());
        assertTrue(product.isAvailable());
        verify(productRepo, times(1)).save(product);
    }

    @Test
    void onOrderPlaced_setsUnavailableWhenStockReachesZero() {
        // Arrange
        Product product = new Product();
        product.setId(2L);
        product.setName("Gadget");
        product.setStock(5);
        product.setAvailable(true);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(5); // exact stock
        item.setUnitPrice(new BigDecimal("200.00"));

        User buyer = new User();
        buyer.setUsername("buyer2");

        Order order = new Order();
        order.setId(2L);
        order.setBuyer(buyer);
        order.setTotalAmount(new BigDecimal("1000.00"));
        order.getItems().add(item);

        OrderPlacedEvent event = new OrderPlacedEvent(this, order);

        // Act
        listener.onOrderPlaced(event);

        // Assert
        assertEquals(0, product.getStock());
        assertFalse(product.isAvailable());
        verify(productRepo, times(1)).save(product);
    }
}
