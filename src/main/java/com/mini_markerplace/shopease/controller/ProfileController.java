package com.mini_markerplace.shopease.controller;

import com.mini_markerplace.shopease.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        Map<String, Object> data = profileService.getProfileData(principal.getName());
        data.forEach(model::addAttribute);
        return "profile";
    }
}
