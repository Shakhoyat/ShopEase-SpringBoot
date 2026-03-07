package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.dto.OrderCreateRequest;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.entity.OrderItem;
import com.mini_markerplace.shopease.entity.Product;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
            Product product = productRepo.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product '" + product.getName()
                                + "': requested " + itemReq.getQuantity()
                                + ", available " + product.getStock());
            }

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

        // Publish event — observers handle stock decrement, audit logging, etc.
        eventPublisher.publishEvent(new OrderPlacedEvent(this, saved));

        return saved;
    }

    /**
     * Retrieve all orders for the authenticated buyer, most recent first.
     *
     * @param buyerUsername the username of the buyer
     * @return list of orders belonging to the buyer
     */
    @Transactional(readOnly = true)
    public List<Order> getMyOrders(String buyerUsername) {
        User buyer = userRepo.findByUsername(buyerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + buyerUsername));
        return orderRepo.findByBuyerIdWithItemsOrderByCreatedAtDesc(buyer.getId());
    }

    /**
     * Retrieve a single order by its ID.
     *
     * @param orderId the order ID
     * @return the order entity
     */
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        return orderRepo.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
    }

    /**
     * Update the status of an existing order.
     *
     * @param orderId   the order ID
     * @param newStatus the new status to set
     * @return the updated order
     */
    public Order updateStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(newStatus);
        return orderRepo.save(order);
    }
}
