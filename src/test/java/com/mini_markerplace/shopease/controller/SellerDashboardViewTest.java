package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.dto.SellerStatsResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.OrderService;
import com.mini_markerplace.shopease.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SellerController.class)
@Import(SecurityConfig.class)
class SellerDashboardViewTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private SellerStatsResponse buildStats() {
        return new SellerStatsResponse(5, 20, new BigDecimal("500.00"), 8, 2);
    }

    private ProductResponse buildProduct(int stock) {
        return new ProductResponse(1L, "Test Product", "A test product",
                new BigDecimal("29.99"), stock, true, "seller1", LocalDateTime.now());
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerDashboard_containsKPIStats() throws Exception {
        when(productService.findBySellerUsername("seller1")).thenReturn(List.of());
        when(productService.getSellerStats("seller1")).thenReturn(buildStats());

        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Total Products")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Units Sold")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Revenue")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Orders Received")));
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerDashboard_containsProductsTable() throws Exception {
        when(productService.findBySellerUsername("seller1")).thenReturn(List.of(buildProduct(50)));
        when(productService.getSellerStats("seller1")).thenReturn(buildStats());

        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Your Products")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Test Product")));
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerDashboard_containsAddProductForm() throws Exception {
        when(productService.findBySellerUsername("seller1")).thenReturn(List.of());
        when(productService.getSellerStats("seller1")).thenReturn(buildStats());

        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Add New Product")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("addProductForm")));
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerDashboard_stockColorCoding() throws Exception {
        ProductResponse lowStock = buildProduct(5);
        when(productService.findBySellerUsername("seller1")).thenReturn(List.of(lowStock));
        when(productService.getSellerStats("seller1")).thenReturn(buildStats());

        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("bg-red-100 text-red-800")));
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerOrders_containsDataTable() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setTotalAmount(new BigDecimal("100.00"));
        order.setCreatedAt(LocalDateTime.now());
        order.setItems(new ArrayList<>());
        User buyer = new User();
        buyer.setUsername("buyer1");
        order.setBuyer(buyer);

        when(orderService.getSellerOrders("seller1")).thenReturn(List.of(order));

        mockMvc.perform(get("/seller/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Seller Orders")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("buyer1")));
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerOrders_emptyState_showsMessage() throws Exception {
        when(orderService.getSellerOrders("seller1")).thenReturn(List.of());

        mockMvc.perform(get("/seller/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No orders yet")));
    }
}
