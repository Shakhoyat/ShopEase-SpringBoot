package com.mini_markerplace.shopease.controller.api;

import com.mini_markerplace.shopease.dto.OrderCreateRequest;
import com.mini_markerplace.shopease.dto.OrderResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.stream.Collectors;

/**
 * REST API controller for Order operations (versioned under /api/v1).
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderApiController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderCreateRequest request,
            Principal principal) {
        Order order = orderService.placeOrder(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(order));
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getMyOrders(
            Principal principal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        // P1-4: paginated response replaces unbounded list
        Page<OrderResponse> orders = orderService.getMyOrders(principal.getName(), pageable)
                .map(this::toResponse);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id, Principal principal) {
        // P0-2: ownership enforced — caller may only see their own order (admins exempt)
        Order order = orderService.getOrderById(id, principal.getName());
        return ResponseEntity.ok(toResponse(order));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")  // P1-1: restrict status updates
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam Order.OrderStatus status) {
        Order updated = orderService.updateStatus(id, status);
        return ResponseEntity.ok(toResponse(updated));
    }

    private OrderResponse toResponse(Order order) {
        java.util.List<OrderResponse.OrderItemResponse> items = order.getItems().stream()
                .map(oi -> new OrderResponse.OrderItemResponse(
                        oi.getProduct().getId(),
                        oi.getProduct().getName(),
                        oi.getQuantity(),
                        oi.getUnitPrice()))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getBuyer().getUsername(),
                order.getStatus().name(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items);
    }
}
