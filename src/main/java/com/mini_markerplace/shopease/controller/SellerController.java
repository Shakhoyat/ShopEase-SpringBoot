package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.dto.ProductCreateRequest;
import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.dto.SellerStatsResponse;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.service.OrderService;
import com.mini_markerplace.shopease.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/seller")
@RequiredArgsConstructor
public class SellerController {

    private final ProductService productService;
    private final OrderService orderService;

    @GetMapping("/products")
    public String sellerProducts(Principal principal, Model model) {
        List<ProductResponse> products = productService.findBySellerUsername(principal.getName());
        SellerStatsResponse stats = productService.getSellerStats(principal.getName());
        model.addAttribute("products", products);
        model.addAttribute("stats", stats);
        model.addAttribute("productCreateRequest", new ProductCreateRequest());
        return "seller/products";
    }

    @PostMapping("/products")
    public String createProduct(@Valid @ModelAttribute("productCreateRequest") ProductCreateRequest request,
            BindingResult result, Principal principal,
            Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            List<ProductResponse> products = productService.findBySellerUsername(principal.getName());
            SellerStatsResponse stats = productService.getSellerStats(principal.getName());
            model.addAttribute("products", products);
            model.addAttribute("stats", stats);
            return "seller/products";
        }

        try {
            productService.createProduct(request, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Product created successfully!");
            return "redirect:/seller/products";
        } catch (Exception e) {
            List<ProductResponse> products = productService.findBySellerUsername(principal.getName());
            SellerStatsResponse stats = productService.getSellerStats(principal.getName());
            model.addAttribute("products", products);
            model.addAttribute("stats", stats);
            model.addAttribute("error", e.getMessage());
            return "seller/products";
        }
    }

    @GetMapping("/products/{id}/edit")
    public String editProductForm(@PathVariable Long id, Principal principal, Model model) {
        ProductResponse product = productService.findById(id);
        ProductCreateRequest editRequest = new ProductCreateRequest(
                product.getName(), product.getDescription(), product.getCategory(),
                product.getPrice(), product.getStock());
        model.addAttribute("productCreateRequest", editRequest);
        model.addAttribute("productId", id);
        return "seller/edit-product";
    }

    @PostMapping("/products/{id}/edit")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute("productCreateRequest") ProductCreateRequest request,
                                BindingResult result, Principal principal,
                                Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("productId", id);
            return "seller/edit-product";
        }
        try {
            productService.updateProduct(id, request, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Product updated successfully!");
            return "redirect:/seller/products";
        } catch (Exception e) {
            model.addAttribute("productId", id);
            model.addAttribute("error", e.getMessage());
            return "seller/edit-product";
        }
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            productService.deleteById(id, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Product deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/seller/products";
    }

    @GetMapping("/orders")
    public String sellerOrders(Principal principal, Model model) {
        List<Order> orders = orderService.getSellerOrders(principal.getName());
        model.addAttribute("orders", orders);
        return "seller/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam Order.OrderStatus status,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {
        orderService.updateSellerOrderStatus(id, principal.getName(), status);
        redirectAttributes.addFlashAttribute("success", "Order status updated successfully!");
        return "redirect:/seller/orders";
    }
}
