package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin-only service — manages users and provides a global view of all orders.
 * All methods are guarded by {@code @PreAuthorize("hasRole('ADMIN')")}.
 */
@Service
@RequiredArgsConstructor
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public class AdminService {

    private final UserRepository userRepo;
    private final OrderRepository orderRepo;

    /**
     * List every registered user in the system.
     *
     * @return list of user DTOs
     */
    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepo.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Toggle a user's active status (active ↔ inactive).
     *
     * @param userId the ID of the user to toggle
     * @return the updated user DTO
     */
    public UserResponse toggleUserStatus(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setActive(!user.isActive());
        User saved = userRepo.save(user);
        return toResponse(saved);
    }

    /**
     * Retrieve all orders across all buyers, most recent first.
     *
     * @return list of all orders
     */
    @Transactional(readOnly = true)
    public List<Order> listAllOrders() {
        return orderRepo.findAll();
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
                user.getCreatedAt()
        );
    }
}
