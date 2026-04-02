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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full-stack integration test for the Order placement flow.
 * Uses @SpringBootTest to load the entire application context with H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderFlowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ProductRepository productRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private RoleRepository roleRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    private Product testProduct;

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

        // Create a seller with a product
        User seller;
        if (!userRepo.existsByUsername("orderseller")) {
            seller = new User();
            seller.setUsername("orderseller");
            seller.setEmail("orderseller@test.com");
            seller.setPassword(passwordEncoder.encode("pass123"));
            seller.setActive(true);
            seller.setRoles(Set.of(roleRepo.findByName(Role.RoleName.SELLER).get()));
            seller = userRepo.save(seller);
        } else {
            seller = userRepo.findByUsername("orderseller").get();
        }

        // Create a buyer
        if (!userRepo.existsByUsername("orderbuyer")) {
            User buyer = new User();
            buyer.setUsername("orderbuyer");
            buyer.setEmail("orderbuyer@test.com");
            buyer.setPassword(passwordEncoder.encode("pass123"));
            buyer.setActive(true);
            buyer.setRoles(Set.of(roleRepo.findByName(Role.RoleName.BUYER).get()));
            userRepo.save(buyer);
        }

        testProduct = new Product();
        testProduct.setName("Test Gadget");
        testProduct.setDescription("For order test");
        testProduct.setCategory("Electronics");
        testProduct.setPrice(BigDecimal.valueOf(49.99));
        testProduct.setStock(20);
        testProduct.setAvailable(true);
        testProduct.setSeller(seller);
        testProduct = productRepo.save(testProduct);
    }

    @Test
    @WithMockUser(username = "orderbuyer", roles = "BUYER")
    void placeOrder_viaApi_shouldReturn201() throws Exception {
        String json = """
                {
                    "items": [{
                        "productId": %d,
                        "quantity": 2
                    }]
                }
                """.formatted(testProduct.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.buyerUsername").value("orderbuyer"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.items[0].productName").value("Test Gadget"));
    }

    @Test
    @WithMockUser(username = "orderbuyer", roles = "BUYER")
    void getMyOrders_afterPlacement_shouldReturnOrders() throws Exception {
        // First place an order
        String json = """
                {
                    "items": [{
                        "productId": %d,
                        "quantity": 1
                    }]
                }
                """.formatted(testProduct.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        // Then fetch orders — API now returns a Page, check content array
        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].buyerUsername").value("orderbuyer"));
    }

    @Test
    @WithMockUser(username = "orderbuyer", roles = "BUYER")
    void placeOrder_insufficientStock_shouldReturn400() throws Exception {
        String json = """
                {
                    "items": [{
                        "productId": %d,
                        "quantity": 999
                    }]
                }
                """.formatted(testProduct.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }
}
