package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.dto.SellerStatsResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.OrderService;
import com.mini_markerplace.shopease.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SellerController.class)
@Import(SecurityConfig.class)
class SellerControllerEnhancementTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private SellerStatsResponse buildStats() {
        return new SellerStatsResponse(5, 20, new BigDecimal("500.00"), 8, 1);
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerProducts_asSeller_returnsOkWithStats() throws Exception {
        when(productService.findBySellerUsername("seller1")).thenReturn(List.of());
        when(productService.getSellerStats("seller1")).thenReturn(buildStats());

        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("seller/products"))
                .andExpect(model().attributeExists("products", "stats"));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void sellerProducts_asBuyer_returnsForbidden() throws Exception {
        mockMvc.perform(get("/seller/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void sellerOrders_asSeller_returnsOk() throws Exception {
        when(orderService.getSellerOrders("seller1")).thenReturn(List.of());

        mockMvc.perform(get("/seller/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("seller/orders"))
                .andExpect(model().attributeExists("orders"));
    }

    @Test
    @WithMockUser(roles = "BUYER")
    void sellerOrders_asBuyer_returnsForbidden() throws Exception {
        mockMvc.perform(get("/seller/orders"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void updateSellerOrderStatus_asSeller_redirects() throws Exception {
        mockMvc.perform(post("/seller/orders/1/status")
                        .param("status", "CONFIRMED")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/seller/orders"));

        verify(orderService).updateSellerOrderStatus(1L, "seller1", Order.OrderStatus.CONFIRMED);
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void createProduct_asSeller_redirectsOnSuccess() throws Exception {
        when(productService.findBySellerUsername("seller1")).thenReturn(List.of());
        when(productService.getSellerStats("seller1")).thenReturn(buildStats());
        when(productService.createProduct(any(), anyString())).thenReturn(
                new ProductResponse(1L, "Test", "Desc", "Electronics",
                        new BigDecimal("10.00"), 10, true, "seller1", null));

        mockMvc.perform(post("/seller/products")
                        .param("name", "Test Product")
                        .param("description", "A test product description")
                        .param("price", "29.99")
                        .param("stock", "50")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/seller/products"));
    }

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void deleteProduct_asSeller_redirectsOnSuccess() throws Exception {
        mockMvc.perform(post("/seller/products/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/seller/products"));

        verify(productService).deleteById(1L, "seller1");
    }
}
