package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.dto.ProductResponse;
import com.mini_markerplace.shopease.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/products")
    public String listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String dir,
            Model model) {

        // Normalize empty strings to null so JPQL ':param IS NULL' works
        if (search != null && search.isBlank())
            search = null;
        if (category != null && category.isBlank())
            category = null;

        // Build sort from parameters
        Sort sortObj;
        switch (sort) {
            case "price":
                sortObj = dir.equalsIgnoreCase("asc") ? Sort.by("price").ascending() : Sort.by("price").descending();
                break;
            case "name":
                sortObj = dir.equalsIgnoreCase("asc") ? Sort.by("name").ascending() : Sort.by("name").descending();
                break;
            default:
                sortObj = dir.equalsIgnoreCase("asc") ? Sort.by("createdAt").ascending()
                        : Sort.by("createdAt").descending();
                break;
        }

        Page<ProductResponse> products = productService.search(search, category,
                PageRequest.of(page, size, sortObj));

        model.addAttribute("products", products);
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("search", search);
        model.addAttribute("category", category);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "products/list";
    }

    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        ProductResponse product = productService.findById(id);
        model.addAttribute("product", product);
        return "products/detail";
    }
}
