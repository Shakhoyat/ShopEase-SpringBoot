package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.RegisterRequest;
import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.exception.DuplicateResourceException;
import com.mini_markerplace.shopease.repository.RoleRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private RoleRepository roleRepo;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_happyPath_savesUser() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testbuyer");
        request.setEmail("buyer@test.com");
        request.setPassword("password123");
        request.setRole("BUYER");

        Role buyerRole = new Role();
        buyerRole.setId(1L);
        buyerRole.setName(Role.RoleName.BUYER);

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("testbuyer");
        savedUser.setEmail("buyer@test.com");
        savedUser.setPassword("$2a$encoded");
        savedUser.setActive(true);
        savedUser.setRoles(Set.of(buyerRole));
        savedUser.setCreatedAt(LocalDateTime.now());

        when(userRepo.existsByUsername("testbuyer")).thenReturn(false);
        when(userRepo.existsByEmail("buyer@test.com")).thenReturn(false);
        when(roleRepo.findByName(Role.RoleName.BUYER)).thenReturn(Optional.of(buyerRole));
        when(encoder.encode("password123")).thenReturn("$2a$encoded");
        when(userRepo.save(any(User.class))).thenReturn(savedUser);

        // Act
        UserResponse response = userService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("testbuyer", response.getUsername());
        assertEquals("buyer@test.com", response.getEmail());
        assertTrue(response.isActive());
        assertTrue(response.getRoles().contains("BUYER"));
        verify(userRepo).save(any(User.class));
    }

    @Test
    void register_duplicateUsername_throwsDuplicateResourceException() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("existinguser");
        request.setEmail("new@test.com");
        request.setPassword("password123");
        request.setRole("BUYER");

        when(userRepo.existsByUsername("existinguser")).thenReturn(true);

        // Act & Assert
        DuplicateResourceException ex = assertThrows(
                DuplicateResourceException.class,
                () -> userService.register(request)
        );
        assertTrue(ex.getMessage().contains("existinguser"));
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void register_invalidRole_throwsException() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("new@test.com");
        request.setPassword("password123");
        request.setRole("INVALID_ROLE");

        when(userRepo.existsByUsername("newuser")).thenReturn(false);
        when(userRepo.existsByEmail("new@test.com")).thenReturn(false);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(request)
        );
        verify(userRepo, never()).save(any(User.class));
    }
}
