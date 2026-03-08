package com.mini_markerplace.shopease.integration;

import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.RoleRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full-stack integration test — loads the complete Spring application context
 * with H2, exercises user registration and authentication flows end-to-end.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserRegistrationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepo;
    @Autowired private RoleRepository roleRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void seedRoles() {
        if (!roleRepo.existsByName(Role.RoleName.BUYER)) {
            Role buyer = new Role();
            buyer.setName(Role.RoleName.BUYER);
            roleRepo.save(buyer);
        }
        if (!roleRepo.existsByName(Role.RoleName.SELLER)) {
            Role seller = new Role();
            seller.setName(Role.RoleName.SELLER);
            roleRepo.save(seller);
        }
        if (!roleRepo.existsByName(Role.RoleName.ADMIN)) {
            Role admin = new Role();
            admin.setName(Role.RoleName.ADMIN);
            roleRepo.save(admin);
        }
    }

    @Test
    void registerNewBuyer_shouldPersistAndRedirect() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "integrationbuyer")
                        .param("email", "ib@test.com")
                        .param("password", "password123")
                        .param("role", "BUYER")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        assert userRepo.existsByUsername("integrationbuyer");
    }

    @Test
    void registerDuplicateUsername_shouldReturnToFormWithError() throws Exception {
        // Seed a pre-existing user
        User existing = new User();
        existing.setUsername("dupuser");
        existing.setEmail("dup@test.com");
        existing.setPassword(passwordEncoder.encode("pass123"));
        existing.setActive(true);
        existing.setRoles(Set.of(roleRepo.findByName(Role.RoleName.BUYER).get()));
        userRepo.save(existing);

        mockMvc.perform(post("/register")
                        .param("username", "dupuser")
                        .param("email", "other@test.com")
                        .param("password", "password123")
                        .param("role", "BUYER")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void loginPage_shouldReturnOk() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedPage_unauthenticated_shouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
