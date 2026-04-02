package com.mini_markerplace.shopease.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private boolean available;
    private String sellerUsername;
    private LocalDateTime createdAt;

    /** Backward-compatible constructor (used by existing tests). */
    public ProductResponse(Long id, String name, String description,
                           BigDecimal price, Integer stock, boolean available,
                           String sellerUsername, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.available = available;
        this.sellerUsername = sellerUsername;
        this.createdAt = createdAt;
    }

    /** Full constructor including category. */
    public ProductResponse(Long id, String name, String description, String category,
                           BigDecimal price, Integer stock, boolean available,
                           String sellerUsername, LocalDateTime createdAt) {
        this(id, name, description, price, stock, available, sellerUsername, createdAt);
        this.category = category;
    }
}
