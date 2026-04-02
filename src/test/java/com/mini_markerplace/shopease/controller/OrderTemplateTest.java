package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.OrderItem;
import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.OrderService;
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

@WebMvcTest(OrderController.class)
@Import(SecurityConfig.class)
class OrderTemplateTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private Order buildOrder() {
        User buyer = new User();
        buyer.setId(1L);
        buyer.setUsername("buyer1");

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");

        Order order = new Order();
        order.setId(1L);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setTotalAmount(new BigDecimal("150.00"));
        order.setCreatedAt(LocalDateTime.now());
        order.setBuyer(buyer);

        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setProduct(product);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("75.00"));
        order.setItems(List.of(item));

        return order;
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void orderDetail_containsStatusTimeline() throws Exception {
        Order order = buildOrder();
        when(orderService.getOrderById(1L, "buyer1")).thenReturn(order);

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pending")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Confirmed")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Shipped")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("data-lucide=\"clock\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("data-lucide=\"truck\"")));
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void orderConfirm_containsCelebrationIcon() throws Exception {
        Order order = buildOrder();
        when(orderService.getOrderById(1L, "buyer1")).thenReturn(order);

        mockMvc.perform(get("/orders/1/confirm"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("data-lucide=\"check-circle\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("animate-bounce")));
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void orderConfirm_containsOrderSummary() throws Exception {
        Order order = buildOrder();
        when(orderService.getOrderById(1L, "buyer1")).thenReturn(order);

        mockMvc.perform(get("/orders/1/confirm"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Order Confirmed!")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("$150.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Next?")));
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void myOrders_containsSummaryStats() throws Exception {
        Order order = buildOrder();
        when(orderService.getMyOrders("buyer1")).thenReturn(List.of(order));

        mockMvc.perform(get("/my-orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Total Orders")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Total Spent")));
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void myOrders_containsFilterTabs() throws Exception {
        Order order = buildOrder();
        when(orderService.getMyOrders("buyer1")).thenReturn(List.of(order));

        mockMvc.perform(get("/my-orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("filter-tab")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pending")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Confirmed")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Shipped")));
    }
}
