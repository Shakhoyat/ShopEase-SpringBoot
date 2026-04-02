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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the Phase-1 enhancement methods added to
 * {@link ProductService}:
 * search(), getAllCategories(), getFeaturedProducts(), and category in
 * createProduct.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceEnhancementTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private ProductService productService;

    // ──────────────── Helper ────────────────

    private User createSeller() {
        Role sellerRole = new Role();
        sellerRole.setId(1L);
        sellerRole.setName(Role.RoleName.SELLER);

        User seller = new User();
        seller.setId(1L);
        seller.setUsername("seller1");
        seller.setRoles(Set.of(sellerRole));
        return seller;
    }

    private Product createProduct(Long id, String name, String category, User seller) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setDescription("Description for " + name);
        p.setCategory(category);
        p.setPrice(new BigDecimal("29.99"));
        p.setStock(50);
        p.setAvailable(true);
        p.setSeller(seller);
        p.setCreatedAt(LocalDateTime.now());
        return p;
    }

    // ──────────────── search() tests ────────────────

    @Test
    void search_withKeyword_delegatesToRepository() {
        User seller = createSeller();
        Product p = createProduct(1L, "Bluetooth Headphones", "Electronics", seller);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(p), pageable, 1);

        when(productRepo.searchProducts("%bluetooth%", null, pageable)).thenReturn(page);

        Page<ProductResponse> result = productService.search("bluetooth", null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Bluetooth Headphones", result.getContent().get(0).getName());
        verify(productRepo).searchProducts("%bluetooth%", null, pageable);
    }

    @Test
    void search_withCategory_filtersCorrectly() {
        User seller = createSeller();
        Product p = createProduct(1L, "Yoga Mat", "Fitness", seller);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(p), pageable, 1);

        when(productRepo.searchProducts(null, "Fitness", pageable)).thenReturn(page);

        Page<ProductResponse> result = productService.search(null, "Fitness", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Fitness", result.getContent().get(0).getCategory());
        verify(productRepo).searchProducts(null, "Fitness", pageable);
    }

    @Test
    void search_withSearchAndCategory_combinesBothFilters() {
        User seller = createSeller();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(productRepo.searchProducts("%headphones%", "Fashion", pageable)).thenReturn(emptyPage);

        Page<ProductResponse> result = productService.search("headphones", "Fashion", pageable);

        assertEquals(0, result.getTotalElements());
        verify(productRepo).searchProducts("%headphones%", "Fashion", pageable);
    }

    @Test
    void search_withNullParams_returnsAllAvailable() {
        User seller = createSeller();
        Product p1 = createProduct(1L, "Widget A", "Electronics", seller);
        Product p2 = createProduct(2L, "Widget B", "Fitness", seller);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(p1, p2), pageable, 2);

        when(productRepo.searchProducts(null, null, pageable)).thenReturn(page);

        Page<ProductResponse> result = productService.search(null, null, pageable);

        assertEquals(2, result.getTotalElements());
        verify(productRepo).searchProducts(null, null, pageable);
    }

    // ──────────────── getAllCategories() tests ────────────────

    @Test
    void getAllCategories_returnsDistinctCategories() {
        when(productRepo.findAllCategories())
                .thenReturn(List.of("Books & Stationery", "Electronics", "Fashion", "Fitness"));

        List<String> categories = productService.getAllCategories();

        assertEquals(4, categories.size());
        assertTrue(categories.contains("Electronics"));
        assertTrue(categories.contains("Fitness"));
        verify(productRepo).findAllCategories();
    }

    @Test
    void getAllCategories_whenNone_returnsEmptyList() {
        when(productRepo.findAllCategories()).thenReturn(List.of());

        List<String> categories = productService.getAllCategories();

        assertTrue(categories.isEmpty());
        verify(productRepo).findAllCategories();
    }

    // ──────────────── getFeaturedProducts() tests ────────────────

    @Test
    void getFeaturedProducts_returnsUpTo4Newest() {
        User seller = createSeller();
        List<Product> products = List.of(
                createProduct(1L, "Product A", "Electronics", seller),
                createProduct(2L, "Product B", "Fitness", seller),
                createProduct(3L, "Product C", "Fashion", seller),
                createProduct(4L, "Product D", "Home & Kitchen", seller));

        when(productRepo.findTop4ByAvailableTrueOrderByCreatedAtDesc()).thenReturn(products);

        List<ProductResponse> featured = productService.getFeaturedProducts();

        assertEquals(4, featured.size());
        assertEquals("Product A", featured.get(0).getName());
        assertEquals("Product D", featured.get(3).getName());
        verify(productRepo).findTop4ByAvailableTrueOrderByCreatedAtDesc();
    }

    @Test
    void getFeaturedProducts_whenEmpty_returnsEmptyList() {
        when(productRepo.findTop4ByAvailableTrueOrderByCreatedAtDesc()).thenReturn(List.of());

        List<ProductResponse> featured = productService.getFeaturedProducts();

        assertTrue(featured.isEmpty());
    }

    // ──────────────── category in createProduct ────────────────

    @Test
    void createProduct_withCategory_setsCategory() {
        User seller = createSeller();
        ProductCreateRequest req = new ProductCreateRequest(
                "Yoga Mat", "Premium mat", "Fitness", new BigDecimal("27.99"), 50);

        Product saved = createProduct(10L, "Yoga Mat", "Fitness", seller);

        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(productRepo.save(any(Product.class))).thenReturn(saved);

        ProductResponse response = productService.createProduct(req, "seller1");

        assertNotNull(response);
        assertEquals("Fitness", response.getCategory());
        verify(productRepo).save(any(Product.class));
    }

    @Test
    void createProduct_withoutCategory_categoryIsNull() {
        User seller = createSeller();
        ProductCreateRequest req = new ProductCreateRequest(
                "Widget", "A widget", new BigDecimal("10.00"), 5);

        Product saved = new Product();
        saved.setId(11L);
        saved.setName("Widget");
        saved.setDescription("A widget");
        saved.setCategory(null);
        saved.setPrice(new BigDecimal("10.00"));
        saved.setStock(5);
        saved.setAvailable(true);
        saved.setSeller(seller);
        saved.setCreatedAt(LocalDateTime.now());

        when(userRepo.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(productRepo.save(any(Product.class))).thenReturn(saved);

        ProductResponse response = productService.createProduct(req, "seller1");

        assertNotNull(response);
        assertNull(response.getCategory());
    }

    // ──────────────── toResponse includes category ────────────────

    @Test
    void search_responseIncludesCategory() {
        User seller = createSeller();
        Product p = createProduct(1L, "Headphones", "Electronics", seller);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(p), pageable, 1);

        when(productRepo.searchProducts(any(), any(), any())).thenReturn(page);

        Page<ProductResponse> result = productService.search(null, null, pageable);

        ProductResponse dto = result.getContent().get(0);
        assertEquals("Electronics", dto.getCategory());
        assertEquals("Headphones", dto.getName());
        assertEquals("seller1", dto.getSellerUsername());
    }
}
