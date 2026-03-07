package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
class ProfileViewTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepo;

    @MockitoBean
    private OrderRepository orderRepo;

    @MockitoBean
    private ProductRepository productRepo;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private User createUser(String username, Role.RoleName roleName) {
        Role role = new Role(1L, roleName);
        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        user.setEmail(username + "@test.com");
        user.setActive(true);
        user.setRoles(Set.of(role));
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    @Test
    @WithMockUser(username = "testuser")
    void profile_containsAvatarCircle() throws Exception {
        User user = createUser("testuser", Role.RoleName.BUYER);
        when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(orderRepo.findByBuyerId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("bg-gradient-to-br from-primary")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("T")));
    }

    @Test
    @WithMockUser(username = "testuser")
    void profile_containsRoleBadges() throws Exception {
        User user = createUser("testuser", Role.RoleName.BUYER);
        when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(orderRepo.findByBuyerId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("BUYER")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("rounded-full")));
    }

    @Test
    @WithMockUser(username = "buyer1")
    void profile_buyerShowsOrderCount() throws Exception {
        User user = createUser("buyer1", Role.RoleName.BUYER);
        when(userRepo.findByUsername("buyer1")).thenReturn(Optional.of(user));
        when(orderRepo.findByBuyerId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Orders Placed")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("total orders")));
    }

    @Test
    @WithMockUser(username = "seller1")
    void profile_sellerShowsProductCount() throws Exception {
        User user = createUser("seller1", Role.RoleName.SELLER);
        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(user));
        when(productRepo.findBySellerId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Products Listed")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("total products")));
    }
}
