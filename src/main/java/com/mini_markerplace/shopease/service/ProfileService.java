package com.mini_markerplace.shopease.service;

import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.exception.ResourceNotFoundException;
import com.mini_markerplace.shopease.repository.OrderRepository;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;

    @Transactional(readOnly = true)
    public Map<String, Object> getProfileData(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Map<String, Object> data = new HashMap<>();
        data.put("user", user);

        boolean isBuyer = user.getRoles().stream()
                .anyMatch(r -> r.getName().name().equals("BUYER"));
        boolean isSeller = user.getRoles().stream()
                .anyMatch(r -> r.getName().name().equals("SELLER"));

        if (isBuyer) {
            data.put("orderCount", orderRepo.findByBuyerId(user.getId()).size());
        }
        if (isSeller) {
            data.put("productCount", productRepo.findBySellerId(user.getId()).size());
        }

        return data;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getHomepageStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("productCount", productRepo.countByAvailableTrue());
        stats.put("sellerCount", userRepo.countSellers());
        stats.put("orderCount", orderRepo.count());
        return stats;
    }
}
