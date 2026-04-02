package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.AuditLogRepository;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public class AdminService {

    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final AuditLogRepository auditLogRepo;

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepo.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> listUsers(Pageable pageable) {
        return userRepo.findAll(pageable).map(this::toResponse);
    }

    public UserResponse toggleUserStatus(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setActive(!user.isActive());
        User saved = userRepo.save(user);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<Order> listAllOrders() {
        return orderRepo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Page<Order> listAllOrders(Pageable pageable) {
        return orderRepo.findAll(pageable);
    }

    public void updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(status);
        orderRepo.save(order);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepo.count());
        stats.put("totalProducts", productRepo.count());
        stats.put("totalOrders", orderRepo.count());
        stats.put("totalRevenue", orderRepo.sumTotalAmount());
        stats.put("pendingOrders", orderRepo.countByStatus(Order.OrderStatus.PENDING));
        stats.put("lowStockProducts", productRepo.countByStockLessThan(10));
        stats.put("recentOrders", orderRepo.findTop5ByOrderByCreatedAtDesc());
        stats.put("recentAuditLogs", auditLogRepo.findTop10ByOrderByCreatedAtDesc());
        return stats;
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isActive(),
                user.getRoles().stream()
                        .map(r -> r.getName().name())
                        .collect(Collectors.toSet()),
                user.getCreatedAt());
    }
}
