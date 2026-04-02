package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.User;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class AdminDashboardViewTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private Map<String, Object> buildStats(long pendingOrders, long lowStockProducts) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", 10L);
        stats.put("totalProducts", 25L);
        stats.put("totalOrders", 15L);
        stats.put("totalRevenue", new BigDecimal("2500.00"));
        stats.put("pendingOrders", pendingOrders);
        stats.put("lowStockProducts", lowStockProducts);
        stats.put("recentOrders", List.of());
        stats.put("recentAuditLogs", List.of());
        return stats;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_containsKPICards() throws Exception {
        when(adminService.getDashboardStats()).thenReturn(buildStats(0, 0));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Total Users")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Total Products")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Total Orders")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Total Revenue")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("rounded-xl border bg-card")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_containsRecentOrdersTable() throws Exception {
        when(adminService.getDashboardStats()).thenReturn(buildStats(0, 0));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Recent Orders")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_containsActivityFeed() throws Exception {
        when(adminService.getDashboardStats()).thenReturn(buildStats(0, 0));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Activity Feed")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_containsWarningAlerts_whenPendingOrders() throws Exception {
        when(adminService.getDashboardStats()).thenReturn(buildStats(3, 0));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("orders awaiting confirmation")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_containsLowStockAlert_whenLowStock() throws Exception {
        when(adminService.getDashboardStats()).thenReturn(buildStats(0, 5));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("products running low")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void usersTable_rendersWithShadcnStyling() throws Exception {
        UserResponse user = new UserResponse(1L, "admin", "admin@test.com",
                true, Set.of("ADMIN"), LocalDateTime.now());
        when(adminService.listUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("rounded-full bg-gradient-to-br")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("uppercase tracking-wider")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void ordersTable_rendersStatusBadges() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setTotalAmount(new BigDecimal("100.00"));
        order.setCreatedAt(LocalDateTime.now());
        order.setItems(new ArrayList<>());
        User buyer = new User();
        buyer.setUsername("buyer1");
        order.setBuyer(buyer);

        when(adminService.listAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("bg-yellow-100 text-yellow-800")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Confirm")));
    }
}
