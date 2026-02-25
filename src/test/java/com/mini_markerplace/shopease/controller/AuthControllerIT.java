package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link AuthController}.
 * Uses {@code @WebMvcTest} to load only the web layer with Spring Security.
 */
@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void register_validInput_redirectsToLogin() throws Exception {
        when(userService.register(any())).thenReturn(
                new UserResponse(1L, "testbuyer", "test@example.com", true,
                        Set.of("BUYER"), LocalDateTime.now()));

        mockMvc.perform(post("/register")
                        .param("username", "testbuyer")
                        .param("email", "test@example.com")
                        .param("password", "password123")
                        .param("role", "BUYER")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));
    }

    @Test
    void register_invalidInput_staysOnRegisterPage() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "")
                        .param("email", "invalid")
                        .param("password", "")
                        .param("role", "BUYER")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    void loginPage_isAccessibleWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void adminEndpoint_asBuyer_returns403() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }
}
