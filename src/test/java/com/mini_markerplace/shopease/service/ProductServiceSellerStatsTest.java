package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.SellerStatsResponse;
import com.mini_markerplace.shopease.entity.*;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.OrderItemRepository;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceSellerStatsTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private UserRepository userRepo;

    @Mock
    private OrderItemRepository orderItemRepo;

    @Mock
    private OrderRepository orderRepo;

    @InjectMocks
    private ProductService productService;

    private User createSeller(Long id, String username) {
        Role sellerRole = new Role(2L, Role.RoleName.SELLER);
        User seller = new User();
        seller.setId(id);
        seller.setUsername(username);
        seller.setEmail(username + "@test.com");
        seller.setActive(true);
        seller.setRoles(Set.of(sellerRole));
        seller.setCreatedAt(LocalDateTime.now());
        return seller;
    }

    private Product createProduct(Long id, String name, int stock, User seller) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPrice(new BigDecimal("29.99"));
        p.setStock(stock);
        p.setAvailable(true);
        p.setSeller(seller);
        p.setCreatedAt(LocalDateTime.now());
        return p;
    }

    private OrderItem createOrderItem(Product product, int quantity) {
        Order order = new Order();
        order.setId(1L);
        order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity)));

        OrderItem oi = new OrderItem();
        oi.setId(1L);
        oi.setOrder(order);
        oi.setProduct(product);
        oi.setQuantity(quantity);
        oi.setUnitPrice(product.getPrice());
        return oi;
    }

    @Test
    void getSellerStats_returnsCorrectTotals() {
        User seller = createSeller(1L, "seller1");
        Product p1 = createProduct(1L, "Product A", 50, seller);
        Product p2 = createProduct(2L, "Product B", 30, seller);

        OrderItem oi1 = createOrderItem(p1, 5);
        OrderItem oi2 = createOrderItem(p2, 3);
        // Make them have different orders
        Order order2 = new Order();
        order2.setId(2L);
        order2.setTotalAmount(new BigDecimal("89.97"));
        oi2.setOrder(order2);

        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(productRepo.findBySellerId(1L)).thenReturn(List.of(p1, p2));
        when(orderItemRepo.findByProductSellerId(1L)).thenReturn(List.of(oi1, oi2));

        SellerStatsResponse stats = productService.getSellerStats("seller1");

        assertEquals(2, stats.getTotalProducts());
        assertEquals(8, stats.getTotalUnitsSold()); // 5 + 3
        assertEquals(2, stats.getOrdersReceived()); // 2 different orders
        assertEquals(0, stats.getLowStockCount()); // both >= 10
    }

    @Test
    void getSellerStats_withNoProducts_returnsZeroes() {
        User seller = createSeller(1L, "seller1");

        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(productRepo.findBySellerId(1L)).thenReturn(List.of());
        when(orderItemRepo.findByProductSellerId(1L)).thenReturn(List.of());

        SellerStatsResponse stats = productService.getSellerStats("seller1");

        assertEquals(0, stats.getTotalProducts());
        assertEquals(0, stats.getTotalUnitsSold());
        assertEquals(BigDecimal.ZERO, stats.getTotalRevenue());
        assertEquals(0, stats.getOrdersReceived());
        assertEquals(0, stats.getLowStockCount());
    }

    @Test
    void getSellerStats_withNoOrders_returnsZeroSold() {
        User seller = createSeller(1L, "seller1");
        Product p1 = createProduct(1L, "Product A", 50, seller);

        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(productRepo.findBySellerId(1L)).thenReturn(List.of(p1));
        when(orderItemRepo.findByProductSellerId(1L)).thenReturn(List.of());

        SellerStatsResponse stats = productService.getSellerStats("seller1");

        assertEquals(1, stats.getTotalProducts());
        assertEquals(0, stats.getTotalUnitsSold());
        assertEquals(BigDecimal.ZERO, stats.getTotalRevenue());
        assertEquals(0, stats.getOrdersReceived());
    }

    @Test
    void getSellerStats_lowStockCount_calculated() {
        User seller = createSeller(1L, "seller1");
        Product p1 = createProduct(1L, "Low Stock", 5, seller);   // low stock < 10
        Product p2 = createProduct(2L, "Ok Stock", 50, seller);   // ok
        Product p3 = createProduct(3L, "Also Low", 3, seller);    // low stock < 10

        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(productRepo.findBySellerId(1L)).thenReturn(List.of(p1, p2, p3));
        when(orderItemRepo.findByProductSellerId(1L)).thenReturn(List.of());

        SellerStatsResponse stats = productService.getSellerStats("seller1");

        assertEquals(3, stats.getTotalProducts());
        assertEquals(2, stats.getLowStockCount());
    }

    @Test
    void getSellerStats_nonExistentSeller_throwsException() {
        when(userRepo.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getSellerStats("nonexistent"));
    }
}
