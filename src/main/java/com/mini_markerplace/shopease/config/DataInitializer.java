package com.mini_markerplace.shopease.config;

import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.RoleRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(ApplicationArguments args) {
        // Seed roles if they don't exist
        Arrays.stream(Role.RoleName.values()).forEach(roleName -> {
            if (!roleRepo.existsByName(roleName)) {
                Role role = new Role();
                role.setName(roleName);
                roleRepo.save(role);
            }
        });

        // Seed admin user if not present
        if (!userRepo.existsByUsername("admin")) {
            Role adminRole = roleRepo.findByName(Role.RoleName.ADMIN)
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@shopease.com");
            admin.setPassword(encoder.encode("admin123"));
            admin.setActive(true);
            admin.setRoles(Set.of(adminRole));
            userRepo.save(admin);
        }
    }
}
