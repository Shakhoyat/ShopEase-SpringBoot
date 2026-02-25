package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.dto.UserResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Admin-only controller — user management and order overview.
 * URL-level access restricted to ADMIN role via SecurityConfig.
 * Service-level access guarded by {@code @PreAuthorize} on AdminService.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    /**
     * Display all registered users with toggle-status action.
     */
    @GetMapping("/users")
    public String listUsers(Model model) {
        List<UserResponse> users = adminService.listUsers();
        model.addAttribute("users", users);
        return "admin/users";
    }

    /**
     * Toggle a user's active/inactive status, then redirect back to users list.
     */
    @PostMapping("/users/{id}/toggle")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.toggleUserStatus(id);
        redirectAttributes.addFlashAttribute("success", "User status updated successfully!");
        return "redirect:/admin/users";
    }

    /**
     * Display all orders across all buyers.
     */
    @GetMapping("/orders")
    public String listAllOrders(Model model) {
        List<Order> orders = adminService.listAllOrders();
        model.addAttribute("orders", orders);
        return "admin/orders";
    }
}
