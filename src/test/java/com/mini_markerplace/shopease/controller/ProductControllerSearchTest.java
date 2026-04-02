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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the Phase-1 search/filter/sort enhancements
 * added to {@link ProductController}.
 */
@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerSearchTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    // ──────────────── Search ────────────────

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_withSearchParam_passesSearchToService() throws Exception {
        ProductResponse pr = new ProductResponse(
                1L, "Bluetooth Headphones", "Desc", "Electronics",
                new BigDecimal("79.99"), 45, true, "seller1", LocalDateTime.now());
        Page<ProductResponse> page = new PageImpl<>(List.of(pr));

        when(productService.search(eq("bluetooth"), isNull(), any())).thenReturn(page);
        when(productService.getAllCategories()).thenReturn(List.of("Electronics"));

        mockMvc.perform(get("/products").param("search", "bluetooth"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"))
                .andExpect(model().attribute("search", "bluetooth"))
                .andExpect(model().attributeExists("products", "categories"));

        verify(productService).search(eq("bluetooth"), isNull(), any());
    }

    // ──────────────── Category Filter ────────────────

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_withCategoryParam_filtersByCategory() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of());

        when(productService.search(isNull(), eq("Fitness"), any())).thenReturn(page);
        when(productService.getAllCategories()).thenReturn(List.of("Electronics", "Fitness"));

        mockMvc.perform(get("/products").param("category", "Fitness"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"))
                .andExpect(model().attribute("category", "Fitness"));

        verify(productService).search(isNull(), eq("Fitness"), any());
    }

    // ──────────────── Sort ────────────────

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_withSortByPrice_passesCorrectSort() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of());

        when(productService.search(any(), any(), any())).thenReturn(page);
        when(productService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/products")
                        .param("sort", "price")
                        .param("dir", "asc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "price"))
                .andExpect(model().attribute("dir", "asc"));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_withSortByName_passesCorrectSort() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of());

        when(productService.search(any(), any(), any())).thenReturn(page);
        when(productService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/products")
                        .param("sort", "name")
                        .param("dir", "asc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "name"))
                .andExpect(model().attribute("dir", "asc"));
    }

    // ──────────────── Combined Filters ────────────────

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_combinedSearchCategorySort_allParamsPreserved() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of());

        when(productService.search(eq("mat"), eq("Fitness"), any())).thenReturn(page);
        when(productService.getAllCategories()).thenReturn(List.of("Fitness"));

        mockMvc.perform(get("/products")
                        .param("search", "mat")
                        .param("category", "Fitness")
                        .param("sort", "price")
                        .param("dir", "desc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("search", "mat"))
                .andExpect(model().attribute("category", "Fitness"))
                .andExpect(model().attribute("sort", "price"))
                .andExpect(model().attribute("dir", "desc"));

        verify(productService).search(eq("mat"), eq("Fitness"), any());
    }

    // ──────────────── Default Params ────────────────

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_noParams_usesDefaults() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of());

        when(productService.search(isNull(), isNull(), any())).thenReturn(page);
        when(productService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"))
                .andExpect(model().attribute("sort", "createdAt"))
                .andExpect(model().attribute("dir", "desc"));
    }

    // ──────────────── Categories model attribute ────────────────

    @Test
    @WithMockUser(roles = "BUYER")
    void listProducts_categoriesAddedToModel() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of());
        List<String> categories = List.of("Books & Stationery", "Electronics", "Fashion", "Fitness", "Home & Kitchen", "Smartphones");

        when(productService.search(any(), any(), any())).thenReturn(page);
        when(productService.getAllCategories()).thenReturn(categories);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("categories", categories));

        verify(productService).getAllCategories();
    }

    // ──────────────── Security: unauthenticated ────────────────

    @Test
    void listProducts_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().is3xxRedirection());
    }

    // ──────────────── Product detail still works ────────────────

    @Test
    @WithMockUser(roles = "BUYER")
    void productDetail_withValidId_returns200() throws Exception {
        ProductResponse pr = new ProductResponse(
                5L, "Yoga Mat", "Premium mat", "Fitness",
                new BigDecimal("27.99"), 50, true, "fashionhub", LocalDateTime.now());

        when(productService.findById(5L)).thenReturn(pr);

        mockMvc.perform(get("/products/5"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/detail"))
                .andExpect(model().attributeExists("product"));
    }
}
