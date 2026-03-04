package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link HomeController}.
 * Validates the landing page endpoint and its model attributes.
 */
@WebMvcTest(HomeController.class)
@Import(SecurityConfig.class)
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository productRepo;

    @MockitoBean
    private UserRepository userRepo;

    @MockitoBean
    private OrderRepository orderRepo;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void homePage_unauthenticated_returns200() throws Exception {
        when(productRepo.countByAvailableTrue()).thenReturn(18L);
        when(userRepo.countSellers()).thenReturn(2L);
        when(orderRepo.count()).thenReturn(5L);
        when(productService.getFeaturedProducts()).thenReturn(List.of());
        when(productService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("productCount", 18L))
                .andExpect(model().attribute("sellerCount", 2L))
                .andExpect(model().attribute("orderCount", 5L));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void homePage_authenticated_returns200WithStats() throws Exception {
        ProductResponse featured = new ProductResponse(
                1L, "Test Product", "A description", "Electronics",
                new BigDecimal("49.99"), 10, true, "seller1", LocalDateTime.now());

        when(productRepo.countByAvailableTrue()).thenReturn(10L);
        when(userRepo.countSellers()).thenReturn(3L);
        when(orderRepo.count()).thenReturn(0L);
        when(productService.getFeaturedProducts()).thenReturn(List.of(featured));
        when(productService.getAllCategories()).thenReturn(List.of("Electronics", "Fitness"));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("productCount", 10L))
                .andExpect(model().attributeExists("featuredProducts"))
                .andExpect(model().attributeExists("categories"));

        verify(productService).getFeaturedProducts();
        verify(productService).getAllCategories();
    }

    @Test
    void homePage_populatesAllModelAttributes() throws Exception {
        when(productRepo.countByAvailableTrue()).thenReturn(0L);
        when(userRepo.countSellers()).thenReturn(0L);
        when(orderRepo.count()).thenReturn(0L);
        when(productService.getFeaturedProducts()).thenReturn(List.of());
        when(productService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists(
                        "productCount", "sellerCount", "orderCount",
                        "featuredProducts", "categories"));
    }
}
