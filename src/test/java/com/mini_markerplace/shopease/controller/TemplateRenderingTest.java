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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({ ProductController.class, HomeController.class })
@Import(SecurityConfig.class)
class TemplateRenderingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private OrderRepository orderRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private void stubHomeData() {
        when(productRepository.countByAvailableTrue()).thenReturn(10L);
        when(userRepository.countSellers()).thenReturn(2L);
        when(orderRepository.count()).thenReturn(5L);
        when(productService.getFeaturedProducts()).thenReturn(List.of());
        when(productService.getAllCategories()).thenReturn(List.of("Electronics", "Books"));
    }

    private ProductResponse sampleProduct() {
        return new ProductResponse(
                1L, "Test Product", "Test description", "Electronics",
                new BigDecimal("29.99"), 10, true, "seller1", LocalDateTime.now());
    }

    private void stubProductData() {
        ProductResponse product = sampleProduct();
        when(productService.search(any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(product), PageRequest.of(0, 12), 1));
        when(productService.getAllCategories()).thenReturn(List.of("Electronics", "Books"));
        when(productService.findById(1L)).thenReturn(product);
    }

    @Test
    void index_rendersWithLayoutFragments() throws Exception {
        stubHomeData();
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ShopEase")));
    }

    @Test
    void index_containsTailwindCDN() throws Exception {
        stubHomeData();
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("cdn.tailwindcss.com")));
    }

    @Test
    void index_containsLucideIcons() throws Exception {
        stubHomeData();
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lucide")));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void productList_rendersWithTailwindClasses() throws Exception {
        stubProductData();
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("max-w-7xl")))
                .andExpect(content().string(containsString("rounded-xl")));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void productList_containsSearchForm() throws Exception {
        stubProductData();
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"search\"")));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void productList_containsCategoryPills() throws Exception {
        stubProductData();
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Electronics")))
                .andExpect(content().string(containsString("Books")));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void productDetail_rendersWithTailwindLayout() throws Exception {
        stubProductData();
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("cdn.tailwindcss.com")));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void productDetail_containsBreadcrumb() throws Exception {
        stubProductData();
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Products")))
                .andExpect(content().string(containsString("Test Product")));
    }
}
