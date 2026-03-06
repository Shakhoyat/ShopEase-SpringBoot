package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.service.AdminService;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private Map<String, Object> buildStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", 5L);
        stats.put("totalProducts", 18L);
        stats.put("totalOrders", 10L);
        stats.put("totalRevenue", new BigDecimal("1500.00"));
        stats.put("pendingOrders", 3L);
        stats.put("lowStockProducts", 2L);
        stats.put("recentOrders", List.of());
        stats.put("recentAuditLogs", List.of());
        return stats;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_asAdmin_returnsOkWithStats() throws Exception {
        when(adminService.getDashboardStats()).thenReturn(buildStats());

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists("stats"));
    }

    @Test
    @WithMockUser(roles = "SELLER")
    void dashboard_asSeller_returnsForbidden() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void dashboard_asBuyer_returnsForbidden() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    void dashboard_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listUsers_asAdmin_returnsOkWithUsers() throws Exception {
        UserResponse user = new UserResponse(1L, "admin", "admin@test.com",
                true, Set.of("ADMIN"), LocalDateTime.now());
        when(adminService.listUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void toggleUser_asAdmin_redirectsToUsers() throws Exception {
        mockMvc.perform(post("/admin/users/1/toggle").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        verify(adminService).toggleUserStatus(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listOrders_asAdmin_returnsOkWithOrders() throws Exception {
        when(adminService.listAllOrders()).thenReturn(List.of());

        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/orders"))
                .andExpect(model().attributeExists("orders"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateOrderStatus_asAdmin_redirectsToOrders() throws Exception {
        mockMvc.perform(post("/admin/orders/1/status")
                        .param("status", "CONFIRMED")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));

        verify(adminService).updateOrderStatus(1L, Order.OrderStatus.CONFIRMED);
    }
}
