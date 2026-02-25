package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link ProductController} and {@link SellerController}.
 * Validates endpoint accessibility and role-based security restrictions.
 */
@WebMvcTest({ProductController.class, SellerController.class})
@Import(SecurityConfig.class)
class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_authenticated_returns200() throws Exception {
        Page<ProductResponse> emptyPage = new PageImpl<>(List.of());
        when(productService.findAll(any())).thenReturn(emptyPage);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"));
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerProducts_asSeller_returns200() throws Exception {
        when(productService.findBySellerUsername("seller1")).thenReturn(List.of());

        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("seller/products"));
    }

    @Test
    @WithMockUser(username = "buyer1", roles = "BUYER")
    void sellerProducts_asBuyer_returns403() throws Exception {
        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void createProduct_asSeller_redirectsToSellerProducts() throws Exception {
        ProductResponse response = new ProductResponse(
                1L, "Test Product", "Description",
                new BigDecimal("29.99"), 100, true, "seller1", LocalDateTime.now());
        when(productService.createProduct(any(), any())).thenReturn(response);

        mockMvc.perform(post("/seller/products")
                        .param("name", "Test Product")
                        .param("description", "Description")
                        .param("price", "29.99")
                        .param("stock", "100")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/seller/products"));
    }
}
