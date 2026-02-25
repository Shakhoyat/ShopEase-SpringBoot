package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.service.AdminService;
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
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link OrderController} and {@link AdminController}.
 * Validates order placement, order views, and admin access restrictions.
 */
@WebMvcTest({OrderController.class, AdminController.class})
@Import(SecurityConfig.class)
class OrderControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void placeOrder_asBuyer_redirectsToConfirm() throws Exception {
        Order mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setStatus(Order.OrderStatus.PENDING);
        mockOrder.setTotalAmount(new BigDecimal("300.00"));
        mockOrder.setItems(new ArrayList<>());

        User buyer = new User();
        buyer.setUsername("buyer1");
        mockOrder.setBuyer(buyer);

        when(orderService.placeOrder(any(), eq("buyer1"))).thenReturn(mockOrder);

        mockMvc.perform(post("/orders")
                        .param("productId", "10")
                        .param("quantity", "3")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/1/confirm"));
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void adminOrders_asBuyer_returns403() throws Exception {
        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminOrders_asAdmin_returns200() throws Exception {
        when(adminService.listAllOrders()).thenReturn(List.of());

        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/orders"));
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void myOrders_asBuyer_returns200() throws Exception {
        when(orderService.getMyOrders("buyer1")).thenReturn(List.of());

        mockMvc.perform(get("/my-orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/my-orders"));
    }
}
