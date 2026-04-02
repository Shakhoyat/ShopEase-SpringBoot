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
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProfileService profileService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private User createBuyer() {
        Role buyerRole = new Role(1L, Role.RoleName.BUYER);
        User user = new User();
        user.setId(1L);
        user.setUsername("buyer1");
        user.setEmail("buyer1@test.com");
        user.setActive(true);
        user.setRoles(Set.of(buyerRole));
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    private User createSeller() {
        Role sellerRole = new Role(2L, Role.RoleName.SELLER);
        User user = new User();
        user.setId(2L);
        user.setUsername("seller1");
        user.setEmail("seller1@test.com");
        user.setActive(true);
        user.setRoles(Set.of(sellerRole));
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    @Test
    @WithMockUser(username = "buyer1")
    void profile_authenticated_returnsOk() throws Exception {
        User buyer = createBuyer();
        Map<String, Object> data = new HashMap<>();
        data.put("user", buyer);
        data.put("orderCount", 0);
        when(profileService.getProfileData("buyer1")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void profile_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "buyer1")
    void profile_asBuyer_hasOrderCount() throws Exception {
        User buyer = createBuyer();
        Map<String, Object> data = new HashMap<>();
        data.put("user", buyer);
        data.put("orderCount", 0);
        when(profileService.getProfileData("buyer1")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("orderCount"));
    }

    @Test
    @WithMockUser(username = "seller1")
    void profile_asSeller_hasProductCount() throws Exception {
        User seller = createSeller();
        Map<String, Object> data = new HashMap<>();
        data.put("user", seller);
        data.put("productCount", 0);
        when(profileService.getProfileData("seller1")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("productCount"));
    }

    @Test
    @WithMockUser(username = "buyer1")
    void profile_containsUserInfo() throws Exception {
        User buyer = createBuyer();
        Map<String, Object> data = new HashMap<>();
        data.put("user", buyer);
        data.put("orderCount", 0);
        when(profileService.getProfileData("buyer1")).thenReturn(data);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("user", buyer));
    }
}
