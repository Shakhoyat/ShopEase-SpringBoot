package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.dto.OrderCreateRequest;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

/**
 * Handles order placement, order history, and order detail views.
 * Only authenticated buyers should access these endpoints.
 */
@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Place a new order from the product detail "Buy Now" form.
     * Accepts productId and quantity as form parameters, builds an
     * {@link OrderCreateRequest}, delegates to {@link OrderService#placeOrder}.
     */
    @PostMapping("/orders")
    public String placeOrder(@RequestParam Long productId,
            @RequestParam Integer quantity,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        OrderCreateRequest.OrderItemRequest itemRequest = new OrderCreateRequest.OrderItemRequest(productId, quantity);
        OrderCreateRequest request = new OrderCreateRequest(List.of(itemRequest));

        Order order = orderService.placeOrder(request, principal.getName());
        redirectAttributes.addFlashAttribute("order", order);
        return "redirect:/orders/" + order.getId() + "/confirm";
    }

    /**
     * Display the order confirmation page after a successful purchase.
     */
    @GetMapping("/orders/{id}/confirm")
    public String orderConfirmation(@PathVariable Long id, Principal principal, Model model) {
        Order order = orderService.getOrderById(id, principal.getName());
        model.addAttribute("order", order);
        return "orders/confirm";
    }

    /**
     * List all orders for the currently authenticated buyer.
     */
    @GetMapping("/my-orders")
    public String myOrders(Principal principal, Model model) {
        List<Order> orders = orderService.getMyOrders(principal.getName());
        model.addAttribute("orders", orders);
        return "orders/my-orders";
    }

    /**
     * Display the detail view of a single order.
     */
    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Principal principal, Model model) {
        Order order = orderService.getOrderById(id, principal.getName());
        model.addAttribute("order", order);
        return "orders/detail";
    }
}
