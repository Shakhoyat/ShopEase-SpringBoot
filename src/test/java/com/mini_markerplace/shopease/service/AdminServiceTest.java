package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private OrderRepository orderRepo;

    @InjectMocks
    private AdminService adminService;

    @Test
    void toggleUserStatus_flipsActiveFlagAndSaves() {
        // Arrange
        Role sellerRole = new Role();
        sellerRole.setId(2L);
        sellerRole.setName(Role.RoleName.SELLER);

        User user = new User();
        user.setId(5L);
        user.setUsername("seller1");
        user.setEmail("seller1@test.com");
        user.setActive(true); // currently active
        user.setRoles(Set.of(sellerRole));
        user.setCreatedAt(LocalDateTime.now());

        when(userRepo.findById(5L)).thenReturn(Optional.of(user));
        when(userRepo.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        UserResponse response = adminService.toggleUserStatus(5L);

        // Assert — active should now be false
        assertFalse(response.isActive());
        assertEquals("seller1", response.getUsername());
        verify(userRepo).save(user);
        assertFalse(user.isActive()); // entity itself was mutated
    }
}
