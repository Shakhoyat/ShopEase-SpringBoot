package com.mini_markerplace.shopease.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SellerStatsResponse {

    private long totalProducts;
    private long totalUnitsSold;
    private BigDecimal totalRevenue;
    private long ordersReceived;
    private long lowStockCount;
}
