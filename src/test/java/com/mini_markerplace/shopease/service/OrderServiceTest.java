package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.OrderCreateRequest;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.event.OrderPlacedEvent;
import com.mini_markerplace.shopease.exception.InsufficientStockException;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import com.mini_markerplace.shopease.service.pricing.PricingContext;
import com.mini_markerplace.shopease.service.pricing.StandardPricingStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepo;

    @Mock
    private ProductRepository productRepo;

    @Mock
    private UserRepository userRepo;

    @Mock
    private PricingContext pricingContext;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placeOrder_happyPath_computesTotalUsingStrategy() {
        // Arrange
        User buyer = new User();
        buyer.setId(1L);
        buyer.setUsername("buyer1");

        Product product = new Product();
        product.setId(10L);
        product.setName("Widget");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(50);

        OrderCreateRequest.OrderItemRequest itemReq =
                new OrderCreateRequest.OrderItemRequest(10L, 3);
        OrderCreateRequest request = new OrderCreateRequest(List.of(itemReq));

        when(userRepo.findByUsername("buyer1")).thenReturn(Optional.of(buyer));
        when(pricingContext.resolve(buyer)).thenReturn(new StandardPricingStrategy());
        when(productRepo.findByIdWithLock(10L)).thenReturn(Optional.of(product));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        // Act
        Order result = orderService.placeOrder(request, "buyer1");

        // Assert
        assertNotNull(result);
        assertEquals(new BigDecimal("300.00"), result.getTotalAmount());
        assertEquals(Order.OrderStatus.PENDING, result.getStatus());
        assertEquals(1, result.getItems().size());
        assertEquals(buyer, result.getBuyer());

        // Verify event published (Observer pattern)
        verify(eventPublisher).publishEvent(any());
        verify(orderRepo).save(any(Order.class));
    }

    @Test
    void placeOrder_insufficientStock_throwsInsufficientStockException() {
        // Arrange
        User buyer = new User();
        buyer.setId(1L);
        buyer.setUsername("buyer1");

        Product product = new Product();
        product.setId(10L);
        product.setName("Widget");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(2); // only 2 available

        OrderCreateRequest.OrderItemRequest itemReq =
                new OrderCreateRequest.OrderItemRequest(10L, 5); // requesting 5
        OrderCreateRequest request = new OrderCreateRequest(List.of(itemReq));

        when(userRepo.findByUsername("buyer1")).thenReturn(Optional.of(buyer));
        when(pricingContext.resolve(buyer)).thenReturn(new StandardPricingStrategy());
        when(productRepo.findByIdWithLock(10L)).thenReturn(Optional.of(product));

        // Act & Assert
        InsufficientStockException ex = assertThrows(
                InsufficientStockException.class,
                () -> orderService.placeOrder(request, "buyer1")
        );
        assertTrue(ex.getMessage().contains("Widget"));
        assertTrue(ex.getMessage().contains("5"));
        assertTrue(ex.getMessage().contains("2"));

        // Verify order NOT saved and event NOT published
        verify(orderRepo, never()).save(any(Order.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void placeOrder_happyPath_publishesOrderPlacedEventWithCorrectPayload() {
        // Arrange
        User buyer = new User();
        buyer.setId(1L);
        buyer.setUsername("buyer1");

        Product product = new Product();
        product.setId(10L);
        product.setName("Widget");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(50);

        OrderCreateRequest.OrderItemRequest itemReq =
                new OrderCreateRequest.OrderItemRequest(10L, 3);
        OrderCreateRequest request = new OrderCreateRequest(List.of(itemReq));

        when(userRepo.findByUsername("buyer1")).thenReturn(Optional.of(buyer));
        when(pricingContext.resolve(buyer)).thenReturn(new StandardPricingStrategy());
        when(productRepo.findByIdWithLock(10L)).thenReturn(Optional.of(product));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        // Act
        orderService.placeOrder(request, "buyer1");

        // Assert — capture the published event and verify its order payload
        ArgumentCaptor<OrderPlacedEvent> eventCaptor =
                ArgumentCaptor.forClass(OrderPlacedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        OrderPlacedEvent event = eventCaptor.getValue();
        assertNotNull(event);
        assertEquals(100L, event.getOrder().getId());
        assertEquals(buyer, event.getOrder().getBuyer());
        assertEquals(new BigDecimal("300.00"), event.getOrder().getTotalAmount());
    }
}
