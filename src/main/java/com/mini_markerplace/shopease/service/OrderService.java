package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.OrderCreateRequest;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.OrderItem;
import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.event.OrderPlacedEvent;
import com.mini_markerplace.shopease.exception.InsufficientStockException;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import com.mini_markerplace.shopease.service.pricing.PricingContext;
import com.mini_markerplace.shopease.service.pricing.PricingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * Core order management service — handles placement, retrieval, and status updates.
 * <p>
 * Uses {@link PricingContext} (Strategy Pattern) for price computation
 * and publishes {@link OrderPlacedEvent} (Observer Pattern) for side-effects.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final PricingContext pricingContext;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Place a new order for the authenticated buyer.
     *
     * @param req            the order creation request containing item details
     * @param buyerUsername   the username of the authenticated buyer
     * @return the persisted {@link Order}
     */
    public Order placeOrder(OrderCreateRequest req, String buyerUsername) {
        User buyer = userRepo.findByUsername(buyerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + buyerUsername));

        PricingStrategy strategy = pricingContext.resolve(buyer);

        Order order = new Order();
        order.setBuyer(buyer);
        order.setStatus(Order.OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderCreateRequest.OrderItemRequest itemReq : req.getItems()) {
            // Pessimistic write lock prevents TOCTOU race: stock check and decrement are now atomic
            Product product = productRepo.findByIdWithLock(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product '" + product.getName()
                                + "': requested " + itemReq.getQuantity()
                                + ", available " + product.getStock());
            }

            // Decrement stock atomically within this transaction (fixes P0-3 TOCTOU race)
            int newStock = product.getStock() - itemReq.getQuantity();
            product.setStock(newStock);
            if (newStock <= 0) {
                product.setAvailable(false);
            }
            productRepo.save(product);

            BigDecimal lineTotal = strategy.calculateFinalPrice(
                    product.getPrice(), itemReq.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setUnitPrice(product.getPrice());

            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(lineTotal);
        }

        order.setTotalAmount(totalAmount);
        Order saved = orderRepo.save(order);

        // Publish event — observers handle audit logging, etc.
        eventPublisher.publishEvent(new OrderPlacedEvent(this, saved));

        return saved;
    }

    /**
     * Retrieve all orders for the authenticated buyer, most recent first (non-paginated, for MVC views).
     */
    @Transactional(readOnly = true)
    public List<Order> getMyOrders(String buyerUsername) {
        User buyer = userRepo.findByUsername(buyerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + buyerUsername));
        return orderRepo.findByBuyerIdWithItemsOrderByCreatedAtDesc(buyer.getId());
    }

    /**
     * Retrieve orders for the authenticated buyer, paginated (for REST API).
     */
    @Transactional(readOnly = true)
    public Page<Order> getMyOrders(String buyerUsername, Pageable pageable) {
        User buyer = userRepo.findByUsername(buyerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + buyerUsername));
        return orderRepo.findByBuyerId(buyer.getId(), pageable);
    }

    /**
     * Retrieve a single order by its ID (admin / internal use — no ownership check).
     */
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        return orderRepo.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
    }

    /**
     * Retrieve a single order by its ID, enforcing ownership.
     * Admins may access any order; buyers/sellers may only access orders they own.
     *
     * @param orderId           the order ID
     * @param requestingUsername the username of the caller
     * @return the order entity
     * @throws AccessDeniedException if the caller does not own the order
     */
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId, String requestingUsername) {
        Order order = orderRepo.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        User caller = userRepo.findByUsername(requestingUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + requestingUsername));

        boolean isAdmin = caller.getRoles().stream()
                .anyMatch(r -> r.getName() == Role.RoleName.ADMIN);
        if (!isAdmin && !order.getBuyer().getUsername().equals(requestingUsername)) {
            throw new AccessDeniedException("You do not have permission to access this order.");
        }
        return order;
    }

    /**
     * Update the status of an existing order (admin/seller only).
     */
    public Order updateStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(newStatus);
        return orderRepo.save(order);
    }

    /**
     * Retrieve all orders that contain products owned by the given seller.
     */
    @Transactional(readOnly = true)
    public List<Order> getSellerOrders(String sellerUsername) {
        User seller = userRepo.findByUsername(sellerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + sellerUsername));
        return orderRepo.findOrdersBySellerId(seller.getId());
    }

    /**
     * Update the status of an order, verifying the seller owns at least one product in it.
     */
    public void updateSellerOrderStatus(Long orderId, String sellerUsername, Order.OrderStatus status) {
        Order order = orderRepo.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        boolean sellerOwnsItem = order.getItems().stream()
                .anyMatch(oi -> oi.getProduct().getSeller().getUsername().equals(sellerUsername));
        if (!sellerOwnsItem) {
            throw new AccessDeniedException("You do not have permission to update this order.");
        }

        order.setStatus(status);
        orderRepo.save(order);
    }
}
