package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.ProductCreateRequest;
import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_happyPath_returnsCorrectDto() {
        // Arrange
        Role sellerRole = new Role();
        sellerRole.setId(1L);
        sellerRole.setName(Role.RoleName.SELLER);

        User seller = new User();
        seller.setId(1L);
        seller.setUsername("seller1");
        seller.setRoles(Set.of(sellerRole));

        ProductCreateRequest req = new ProductCreateRequest(
                "Test Widget", "A fine widget", new BigDecimal("49.99"), 100);

        Product savedProduct = new Product();
        savedProduct.setId(10L);
        savedProduct.setName("Test Widget");
        savedProduct.setDescription("A fine widget");
        savedProduct.setPrice(new BigDecimal("49.99"));
        savedProduct.setStock(100);
        savedProduct.setAvailable(true);
        savedProduct.setSeller(seller);
        savedProduct.setCreatedAt(LocalDateTime.now());

        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(productRepo.save(any(Product.class))).thenReturn(savedProduct);

        // Act
        ProductResponse response = productService.createProduct(req, "seller1");

        // Assert
        assertNotNull(response);
        assertEquals("Test Widget", response.getName());
        assertEquals(new BigDecimal("49.99"), response.getPrice());
        assertEquals(100, response.getStock());
        assertTrue(response.isAvailable());
        assertEquals("seller1", response.getSellerUsername());
        verify(productRepo).save(any(Product.class));
    }

    @Test
    void createProduct_nonSeller_throwsAccessDeniedException() {
        // Arrange
        Role buyerRole = new Role();
        buyerRole.setId(2L);
        buyerRole.setName(Role.RoleName.BUYER);

        User buyer = new User();
        buyer.setId(2L);
        buyer.setUsername("buyer1");
        buyer.setRoles(Set.of(buyerRole));

        ProductCreateRequest req = new ProductCreateRequest(
                "Widget", "desc", new BigDecimal("10.00"), 5);

        when(userRepo.findByUsername("buyer1")).thenReturn(Optional.of(buyer));

        // Act & Assert
        assertThrows(
                AccessDeniedException.class,
                () -> productService.createProduct(req, "buyer1")
        );
        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void findAll_returnsPageOfProductResponse() {
        // Arrange
        User seller = new User();
        seller.setId(1L);
        seller.setUsername("seller1");

        Product p1 = new Product();
        p1.setId(1L);
        p1.setName("Widget A");
        p1.setDescription("Desc A");
        p1.setPrice(new BigDecimal("25.00"));
        p1.setStock(10);
        p1.setAvailable(true);
        p1.setSeller(seller);
        p1.setCreatedAt(LocalDateTime.now());

        Product p2 = new Product();
        p2.setId(2L);
        p2.setName("Widget B");
        p2.setDescription("Desc B");
        p2.setPrice(new BigDecimal("50.00"));
        p2.setStock(20);
        p2.setAvailable(true);
        p2.setSeller(seller);
        p2.setCreatedAt(LocalDateTime.now());

        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(p1, p2), pageable, 2);

        when(productRepo.findByAvailableTrue(pageable)).thenReturn(productPage);

        // Act
        Page<ProductResponse> result = productService.findAll(pageable);

        // Assert
        assertEquals(2, result.getTotalElements());
        assertEquals("Widget A", result.getContent().get(0).getName());
        assertEquals("Widget B", result.getContent().get(1).getName());
        verify(productRepo).findByAvailableTrue(pageable);
    }
}
