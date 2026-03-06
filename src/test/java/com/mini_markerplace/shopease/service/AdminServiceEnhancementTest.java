package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.AuditLog;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.AuditLogRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceEnhancementTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private OrderRepository orderRepo;

    @Mock
    private ProductRepository productRepo;

    @Mock
    private AuditLogRepository auditLogRepo;

    @InjectMocks
    private AdminService adminService;

    private User createUser(Long id, String username, boolean active, Role.RoleName roleName) {
        Role role = new Role();
        role.setId(1L);
        role.setName(roleName);

        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(username + "@test.com");
        user.setActive(active);
        user.setRoles(Set.of(role));
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    @Test
    void listAllUsers_returnsAllUsersAsDTOs() {
        User u1 = createUser(1L, "admin", true, Role.RoleName.ADMIN);
        User u2 = createUser(2L, "seller1", true, Role.RoleName.SELLER);
        when(userRepo.findAll()).thenReturn(List.of(u1, u2));

        List<UserResponse> result = adminService.listUsers();

        assertEquals(2, result.size());
        assertEquals("admin", result.get(0).getUsername());
        assertEquals("seller1", result.get(1).getUsername());
    }

    @Test
    void toggleUserStatus_activatesInactiveUser() {
        User user = createUser(1L, "seller1", false, Role.RoleName.SELLER);
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(userRepo.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse result = adminService.toggleUserStatus(1L);

        assertTrue(result.isActive());
        verify(userRepo).save(user);
    }

    @Test
    void toggleUserStatus_deactivatesActiveUser() {
        User user = createUser(1L, "seller1", true, Role.RoleName.SELLER);
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(userRepo.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse result = adminService.toggleUserStatus(1L);

        assertFalse(result.isActive());
        verify(userRepo).save(user);
    }

    @Test
    void toggleUserStatus_nonExistentUser_throwsException() {
        when(userRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> adminService.toggleUserStatus(999L));
    }

    @Test
    void listAllOrders_returnsSortedOrders() {
        Order o1 = new Order();
        o1.setId(1L);
        Order o2 = new Order();
        o2.setId(2L);
        when(orderRepo.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(o2, o1));

        List<Order> result = adminService.listAllOrders();

        assertEquals(2, result.size());
        assertEquals(2L, result.get(0).getId());
        verify(orderRepo).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void updateOrderStatus_pendingToConfirmed() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(Order.OrderStatus.PENDING);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        adminService.updateOrderStatus(1L, Order.OrderStatus.CONFIRMED);

        assertEquals(Order.OrderStatus.CONFIRMED, order.getStatus());
        verify(orderRepo).save(order);
    }

    @Test
    void updateOrderStatus_confirmedToShipped() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(Order.OrderStatus.CONFIRMED);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        adminService.updateOrderStatus(1L, Order.OrderStatus.SHIPPED);

        assertEquals(Order.OrderStatus.SHIPPED, order.getStatus());
        verify(orderRepo).save(order);
    }

    @Test
    void updateOrderStatus_nonExistentOrder_throwsException() {
        when(orderRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> adminService.updateOrderStatus(999L, Order.OrderStatus.CONFIRMED));
    }

    @Test
    void getDashboardStats_returnsAllMetrics() {
        when(userRepo.count()).thenReturn(5L);
        when(productRepo.count()).thenReturn(18L);
        when(orderRepo.count()).thenReturn(10L);
        when(orderRepo.sumTotalAmount()).thenReturn(new BigDecimal("1500.00"));
        when(orderRepo.countByStatus(Order.OrderStatus.PENDING)).thenReturn(3L);
        when(productRepo.countByStockLessThan(10)).thenReturn(2L);
        when(orderRepo.findTop5ByOrderByCreatedAtDesc()).thenReturn(List.of());
        when(auditLogRepo.findTop10ByOrderByCreatedAtDesc()).thenReturn(List.of());

        Map<String, Object> stats = adminService.getDashboardStats();

        assertEquals(5L, stats.get("totalUsers"));
        assertEquals(18L, stats.get("totalProducts"));
        assertEquals(10L, stats.get("totalOrders"));
        assertEquals(new BigDecimal("1500.00"), stats.get("totalRevenue"));
        assertEquals(3L, stats.get("pendingOrders"));
        assertEquals(2L, stats.get("lowStockProducts"));
        assertNotNull(stats.get("recentOrders"));
        assertNotNull(stats.get("recentAuditLogs"));
    }

    @Test
    void getDashboardStats_withEmptyData_returnsZeroes() {
        when(userRepo.count()).thenReturn(0L);
        when(productRepo.count()).thenReturn(0L);
        when(orderRepo.count()).thenReturn(0L);
        when(orderRepo.sumTotalAmount()).thenReturn(BigDecimal.ZERO);
        when(orderRepo.countByStatus(Order.OrderStatus.PENDING)).thenReturn(0L);
        when(productRepo.countByStockLessThan(10)).thenReturn(0L);
        when(orderRepo.findTop5ByOrderByCreatedAtDesc()).thenReturn(List.of());
        when(auditLogRepo.findTop10ByOrderByCreatedAtDesc()).thenReturn(List.of());

        Map<String, Object> stats = adminService.getDashboardStats();

        assertEquals(0L, stats.get("totalUsers"));
        assertEquals(0L, stats.get("totalProducts"));
        assertEquals(0L, stats.get("totalOrders"));
        assertEquals(BigDecimal.ZERO, stats.get("totalRevenue"));
        assertEquals(0L, stats.get("pendingOrders"));
        assertEquals(0L, stats.get("lowStockProducts"));
    }
}
