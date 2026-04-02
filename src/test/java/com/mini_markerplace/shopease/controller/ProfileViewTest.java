package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
class ProfileViewTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProfileService profileService;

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
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("orderCount", 0);
        when(profileService.getProfileData("testuser")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("bg-gradient-to-br from-primary")))
                .andExpect(content().string(containsString("T")));
    }

    @Test
    @WithMockUser(username = "testuser")
    void profile_containsRoleBadges() throws Exception {
        User user = createUser("testuser", Role.RoleName.BUYER);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("orderCount", 0);
        when(profileService.getProfileData("testuser")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("BUYER")))
                .andExpect(content().string(containsString("rounded-full")));
    }

    @Test
    @WithMockUser(username = "buyer1")
    void profile_buyerShowsOrderCount() throws Exception {
        User user = createUser("buyer1", Role.RoleName.BUYER);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("orderCount", 0);
        when(profileService.getProfileData("buyer1")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Orders Placed")))
                .andExpect(content().string(containsString("total orders")));
    }

    @Test
    @WithMockUser(username = "seller1")
    void profile_sellerShowsProductCount() throws Exception {
        User user = createUser("seller1", Role.RoleName.SELLER);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("productCount", 0);
        when(profileService.getProfileData("seller1")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Products Listed")))
                .andExpect(content().string(containsString("total products")));
    }
}
