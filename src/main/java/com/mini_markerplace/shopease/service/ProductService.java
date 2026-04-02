package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.ProductCreateRequest;
import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.dto.SellerStatsResponse;
import com.mini_markerplace.shopease.entity.OrderItem;
import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.OrderItemRepository;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final OrderItemRepository orderItemRepo;
    private final OrderRepository orderRepo;

    public ProductResponse createProduct(ProductCreateRequest req, String sellerUsername) {
        User seller = userRepo.findByUsername(sellerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + sellerUsername));

        boolean isSeller = seller.getRoles().stream()
                .anyMatch(r -> r.getName().name().equals("SELLER"));
        if (!isSeller) {
            throw new AccessDeniedException("Only sellers can create products");
        }

        Product product = new Product();
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setCategory(req.getCategory());
        product.setPrice(req.getPrice());
        product.setStock(req.getStock());
        product.setAvailable(true);
        product.setSeller(seller);

        return toResponse(productRepo.save(product));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {
        return productRepo.findByAvailableTrue(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public java.util.List<ProductResponse> findBySellerUsername(String username) {
        return productRepo.findBySellerUsername(username).stream()
                .map(this::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    public ProductResponse updateProduct(Long id, ProductCreateRequest req, String sellerUsername) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!product.getSeller().getUsername().equals(sellerUsername)) {
            throw new AccessDeniedException("You can only update your own products");
        }

        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setCategory(req.getCategory());
        product.setPrice(req.getPrice());
        product.setStock(req.getStock());
        product.setAvailable(req.getStock() > 0);

        return toResponse(productRepo.save(product));
    }

    public void deleteById(Long id, String sellerUsername) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!product.getSeller().getUsername().equals(sellerUsername)) {
            throw new AccessDeniedException("You can only delete your own products");
        }

        productRepo.delete(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String search, String category, Pageable pageable) {
        String pattern = (search != null && !search.isBlank()) ? "%" + search.toLowerCase() + "%" : null;
        return productRepo.searchProducts(pattern, category, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    @Cacheable("categories")
    public List<String> getAllCategories() {
        return productRepo.findAllCategories();
    }

    @Transactional(readOnly = true)
    @Cacheable("featuredProducts")
    public List<ProductResponse> getFeaturedProducts() {
        return productRepo.findTop4ByAvailableTrueOrderByCreatedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SellerStatsResponse getSellerStats(String sellerUsername) {
        User seller = userRepo.findByUsername(sellerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + sellerUsername));

        List<Product> products = productRepo.findBySellerId(seller.getId());
        List<OrderItem> orderItems = orderItemRepo.findByProductSellerId(seller.getId());

        long totalProducts = products.size();
        long totalUnitsSold = orderItems.stream().mapToLong(OrderItem::getQuantity).sum();
        BigDecimal totalRevenue = orderItems.stream()
                .map(oi -> oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long ordersReceived = orderItems.stream()
                .map(oi -> oi.getOrder().getId())
                .distinct()
                .count();
        long lowStockCount = products.stream().filter(p -> p.getStock() < 10).count();

        return new SellerStatsResponse(totalProducts, totalUnitsSold, totalRevenue, ordersReceived, lowStockCount);
    }

    @Transactional(readOnly = true)
    public List<com.mini_markerplace.shopease.entity.Order> getSellerOrders(String sellerUsername) {
        User seller = userRepo.findByUsername(sellerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + sellerUsername));
        return orderRepo.findOrdersBySellerId(seller.getId());
    }

    public void updateSellerOrderStatus(Long orderId, String sellerUsername,
            com.mini_markerplace.shopease.entity.Order.OrderStatus status) {
        com.mini_markerplace.shopease.entity.Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(status);
        orderRepo.save(order);
    }

    ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getCategory(),
                p.getPrice(),
                p.getStock(),
                p.isAvailable(),
                p.getSeller().getUsername(),
                p.getCreatedAt());
    }
}
