package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import com.mini_markerplace.shopease.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("productCount", productRepo.countByAvailableTrue());
        model.addAttribute("sellerCount", userRepo.countSellers());
        model.addAttribute("orderCount", orderRepo.count());
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        model.addAttribute("categories", productService.getAllCategories());
        return "index";
    }
}
