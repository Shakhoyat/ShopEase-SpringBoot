package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.config.SecurityConfig;
import com.mini_markerplace.shopease.exception.InsufficientStockException;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import com.mini_markerplace.shopease.service.CustomUserDetailsService;
import com.mini_markerplace.shopease.service.ProductService;
import com.mini_markerplace.shopease.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({ ProductController.class, HomeController.class })
@Import(SecurityConfig.class)
class ErrorPageTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private ProductService productService;

        @MockitoBean
        private ProfileService profileService;

        @MockitoBean
        private ProductRepository productRepository;

        @MockitoBean
        private UserRepository userRepository;

        @MockitoBean
        private OrderRepository orderRepository;

        @MockitoBean
        private CustomUserDetailsService customUserDetailsService;

        @Test
        @WithMockUser(roles = "BUYER")
        void error404_rendersWithTailwindLayout() throws Exception {
                when(productService.findById(999L))
                                .thenThrow(new ResourceNotFoundException("Product not found"));

                mockMvc.perform(get("/products/999"))
                                .andExpect(view().name("error/404"))
                                .andExpect(content().string(containsString("Not Found")))
                                .andExpect(content().string(containsString("tailwind.css")));
        }

        @Test
        @WithMockUser(roles = "BUYER")
        void error403_showsAccessDenied() throws Exception {
                mockMvc.perform(get("/admin/users"))
                                .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "BUYER")
        void error400_showsBadRequest() throws Exception {
                when(productService.findById(1L))
                                .thenThrow(new InsufficientStockException("Not enough stock"));

                mockMvc.perform(get("/products/1"))
                                .andExpect(view().name("error/400"))
                                .andExpect(content().string(containsString("Bad Request")));
        }

        @Test
        @WithMockUser(roles = "BUYER")
        void error500_showsServerError() throws Exception {
                when(productService.findById(2L))
                                .thenThrow(new RuntimeException("Unexpected error"));

                mockMvc.perform(get("/products/2"))
                                .andExpect(view().name("error/500"))
                                .andExpect(content().string(containsString("Server Error")));
        }
}
