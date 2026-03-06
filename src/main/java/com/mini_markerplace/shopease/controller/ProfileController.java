package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User user = userRepo.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getName()));

        model.addAttribute("user", user);

        boolean isBuyer = user.getRoles().stream()
                .anyMatch(r -> r.getName().name().equals("BUYER"));
        boolean isSeller = user.getRoles().stream()
                .anyMatch(r -> r.getName().name().equals("SELLER"));

        if (isBuyer) {
            model.addAttribute("orderCount", orderRepo.findByBuyerId(user.getId()).size());
        }
        if (isSeller) {
            model.addAttribute("productCount", productRepo.findBySellerId(user.getId()).size());
        }

        return "profile";
    }
}
