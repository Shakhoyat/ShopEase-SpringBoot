package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.service.ProductService;
import com.mini_markerplace.shopease.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final ProfileService profileService;

    @GetMapping("/")
    public String home(Model model) {
        Map<String, Object> stats = profileService.getHomepageStats();
        stats.forEach(model::addAttribute);
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        model.addAttribute("categories", productService.getAllCategories());
        return "index";
    }
}
