package com.mini_markerplace.shopease.integration;

import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.RoleRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full-stack integration test for the Product REST API.
 * Uses @SpringBootTest to load the entire application context with H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ProductRepository productRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private RoleRepository roleRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    private User seller;

    @BeforeEach
    void setup() {
        if (!roleRepo.existsByName(Role.RoleName.SELLER)) {
            Role role = new Role();
            role.setName(Role.RoleName.SELLER);
            roleRepo.save(role);
        }
        if (!roleRepo.existsByName(Role.RoleName.BUYER)) {
            Role role = new Role();
            role.setName(Role.RoleName.BUYER);
            roleRepo.save(role);
        }
        if (!roleRepo.existsByName(Role.RoleName.ADMIN)) {
            Role role = new Role();
            role.setName(Role.RoleName.ADMIN);
            roleRepo.save(role);
        }

        if (!userRepo.existsByUsername("testseller")) {
            seller = new User();
            seller.setUsername("testseller");
            seller.setEmail("seller@test.com");
            seller.setPassword(passwordEncoder.encode("pass123"));
            seller.setActive(true);
            seller.setRoles(Set.of(roleRepo.findByName(Role.RoleName.SELLER).get()));
            seller = userRepo.save(seller);
        } else {
            seller = userRepo.findByUsername("testseller").get();
        }
    }

    @Test
    @WithMockUser(username = "testseller", roles = "SELLER")
    void createAndGetProduct_shouldReturnCreatedThenOk() throws Exception {
        String json = """
                {
                    "name": "Integration Widget",
                    "description": "A test product",
                    "category": "Electronics",
                    "price": 29.99,
                    "stock": 50
                }
                """;

        // Create — expect 201
        String responseBody = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Integration Widget"))
                .andExpect(jsonPath("$.sellerUsername").value("testseller"))
                .andReturn().getResponse().getContentAsString();

        // Get all — expect our product in the list
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @WithMockUser(username = "testseller", roles = "SELLER")
    void updateProduct_shouldReturnUpdated() throws Exception {
        // Seed a product
        Product p = new Product();
        p.setName("Old Name");
        p.setDescription("Old Desc");
        p.setCategory("Electronics");
        p.setPrice(BigDecimal.valueOf(10.00));
        p.setStock(5);
        p.setAvailable(true);
        p.setSeller(seller);
        p = productRepo.save(p);

        String updateJson = """
                {
                    "name": "Updated Name",
                    "description": "Updated Desc",
                    "category": "Electronics",
                    "price": 19.99,
                    "stock": 100
                }
                """;

        mockMvc.perform(put("/api/v1/products/" + p.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.stock").value(100));
    }

    @Test
    @WithMockUser(username = "testseller", roles = "SELLER")
    void deleteProduct_shouldReturn204() throws Exception {
        Product p = new Product();
        p.setName("To Delete");
        p.setPrice(BigDecimal.valueOf(5.00));
        p.setStock(1);
        p.setAvailable(true);
        p.setSeller(seller);
        p = productRepo.save(p);

        mockMvc.perform(delete("/api/v1/products/" + p.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void getProducts_unauthenticated_shouldReturn3xx() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().is3xxRedirection());
    }
}
