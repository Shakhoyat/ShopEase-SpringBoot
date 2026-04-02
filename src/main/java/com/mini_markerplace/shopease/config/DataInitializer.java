package com.mini_markerplace.shopease.config;

import com.mini_markerplace.shopease.entity.Product;
import com.mini_markerplace.shopease.entity.Role;
import com.mini_markerplace.shopease.entity.User;
import com.mini_markerplace.shopease.repository.ProductRepository;
import com.mini_markerplace.shopease.repository.RoleRepository;
import com.mini_markerplace.shopease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final ProductRepository productRepo;
    private final PasswordEncoder encoder;

    @Value("${seed.admin.password:#{null}}")
    private String adminPassword;

    @Value("${seed.seller.password:#{null}}")
    private String sellerPassword;

    @Value("${seed.buyer.password:#{null}}")
    private String buyerPassword;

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

        // Seed admin user if not present (password from env: SEED_ADMIN_PASSWORD)
        String resolvedAdminPw = adminPassword != null ? adminPassword : "admin_change_me_" + System.nanoTime();
        seedUser("admin", "admin@shopease.com", resolvedAdminPw, Role.RoleName.ADMIN);

        // Seed sellers (password from env: SEED_SELLER_PASSWORD)
        String resolvedSellerPw = sellerPassword != null ? sellerPassword : "seller_change_me_" + System.nanoTime();
        User techstore = seedUser("techstore", "techstore@shopease.com", resolvedSellerPw, Role.RoleName.SELLER);
        User fashionhub = seedUser("fashionhub", "fashionhub@shopease.com", resolvedSellerPw, Role.RoleName.SELLER);

        // Seed buyer (password from env: SEED_BUYER_PASSWORD)
        String resolvedBuyerPw = buyerPassword != null ? buyerPassword : "buyer_change_me_" + System.nanoTime();
        seedUser("buyer1", "buyer1@shopease.com", resolvedBuyerPw, Role.RoleName.BUYER);

        // Seed products only if none exist
        if (productRepo.count() == 0 && techstore != null && fashionhub != null) {
            // --- techstore products (9) ---
            seedProduct("Wireless Bluetooth Headphones",
                    "Premium wireless headphones with deep bass, 30-hour battery life, and active noise cancellation. Perfect for commuting, studying, or working from home.",
                    "Electronics", new BigDecimal("79.99"), 45, techstore);
            seedProduct("USB-C Fast Charging Hub (7-Port)",
                    "Expand your connectivity with this compact 7-port USB-C hub. Features HDMI, USB 3.0, SD card reader, and 100W power delivery pass-through.",
                    "Electronics", new BigDecimal("34.99"), 120, techstore);
            seedProduct("Mechanical Gaming Keyboard RGB",
                    "Full-size mechanical keyboard with hot-swappable Cherry MX switches, per-key RGB lighting, and aluminum frame. Built for gamers and typists.",
                    "Electronics", new BigDecimal("129.99"), 30, techstore);
            seedProduct("Smartphone Screen Protector (3-Pack)",
                    "Ultra-clear tempered glass screen protectors with 9H hardness rating. Bubble-free installation and oleophobic coating. Universal fit for most smartphones.",
                    "Smartphones", new BigDecimal("12.99"), 200, techstore);
            seedProduct("Universal Phone Stand — Adjustable",
                    "Foldable aluminum phone stand with adjustable viewing angles. Compatible with all smartphones and tablets up to 12.9 inches. Non-slip silicone pads.",
                    "Smartphones", new BigDecimal("19.99"), 85, techstore);
            seedProduct("Portable Power Bank 20000mAh",
                    "High-capacity portable charger with dual USB-C and USB-A ports. Supports 22.5W fast charging. LED display shows remaining battery percentage.",
                    "Smartphones", new BigDecimal("44.99"), 60, techstore);
            seedProduct("Noise-Cancelling Study Earplugs",
                    "Premium silicone earplugs designed for studying and sleeping. Reduces noise by 32dB while maintaining speech clarity. Comes with carrying case.",
                    "Books & Stationery", new BigDecimal("14.99"), 150, techstore);
            seedProduct("Resistance Bands Set (5 Levels)",
                    "Complete set of 5 resistance bands from light to extra-heavy. Made from natural latex with reinforced stitching. Includes door anchor and mesh bag.",
                    "Fitness", new BigDecimal("19.99"), 110, techstore);
            seedProduct("Adjustable Jump Rope — Speed Cable",
                    "Professional-grade speed jump rope with ball bearing handles and adjustable steel cable. Perfect for boxing, CrossFit, and cardio workouts.",
                    "Fitness", new BigDecimal("15.99"), 80, techstore);

            // --- fashionhub products (9) ---
            seedProduct("Stainless Steel Insulated Water Bottle",
                    "Double-wall vacuum insulated water bottle keeps drinks cold for 24 hours or hot for 12 hours. BPA-free, leak-proof lid, 750ml capacity.",
                    "Home & Kitchen", new BigDecimal("24.99"), 150, fashionhub);
            seedProduct("Bamboo Desk Organizer with Drawers",
                    "Eco-friendly bamboo desk organizer with 3 drawers, pen holders, and phone slot. Keep your workspace tidy and stylish. Dimensions: 30x20x15cm.",
                    "Home & Kitchen", new BigDecimal("39.99"), 40, fashionhub);
            seedProduct("LED Desk Lamp — Touch Dimmable",
                    "Modern LED desk lamp with 5 brightness levels and 3 color temperatures. Touch-sensitive controls, USB charging port, and flexible gooseneck arm.",
                    "Home & Kitchen", new BigDecimal("29.99"), 75, fashionhub);
            seedProduct("Classic Aviator Sunglasses — UV400",
                    "Timeless aviator sunglasses with UV400 protection and polarized lenses. Lightweight metal frame with spring hinges for all-day comfort.",
                    "Fashion", new BigDecimal("22.99"), 100, fashionhub);
            seedProduct("Canvas Weekender Duffel Bag",
                    "Spacious canvas duffel bag with leather accents and adjustable shoulder strap. Features shoe compartment, multiple pockets, and water-resistant lining.",
                    "Fashion", new BigDecimal("54.99"), 35, fashionhub);
            seedProduct("Minimalist Leather Wallet — RFID Block",
                    "Slim genuine leather wallet with RFID blocking technology. Holds up to 8 cards plus cash. Available in black and brown with gift box packaging.",
                    "Fashion", new BigDecimal("29.99"), 90, fashionhub);
            seedProduct("Premium Hardcover Planner 2026",
                    "A5 hardcover planner with monthly and weekly layouts, habit tracker, goal setting pages, and notes section. 365-day coverage with premium paper.",
                    "Books & Stationery", new BigDecimal("18.99"), 60, fashionhub);
            seedProduct("Erasable Gel Pen Set (12 Colors)",
                    "Set of 12 vibrant erasable gel pens with smooth 0.5mm tips. Thermo-sensitive ink erases cleanly. Perfect for note-taking, journaling, and studying.",
                    "Books & Stationery", new BigDecimal("9.99"), 200, fashionhub);
            seedProduct("Yoga Mat — Non-Slip 6mm Thick",
                    "Premium TPE yoga mat with double-sided non-slip texture. 6mm thick for joint protection. Lightweight, eco-friendly, and comes with carrying strap.",
                    "Fitness", new BigDecimal("27.99"), 50, fashionhub);
        }
    }

    /**
     * Seed a user if not already present.
     * @return the existing or newly created User, or null if role not found
     */
    private User seedUser(String username, String email, String password, Role.RoleName roleName) {
        if (userRepo.existsByUsername(username)) {
            return userRepo.findByUsername(username).orElse(null);
        }
        Role role = roleRepo.findByName(roleName).orElse(null);
        if (role == null) return null;

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setActive(true);
        user.setRoles(Set.of(role));
        return userRepo.save(user);
    }

    /**
     * Seed a single product.
     */
    private void seedProduct(String name, String description, String category,
                             BigDecimal price, int stock, User seller) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);
        product.setAvailable(true);
        product.setSeller(seller);
        productRepo.save(product);
    }
}
