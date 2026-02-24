package com.mini_markerplace.shopease.service.pricing;

import java.math.BigDecimal;

/**
 * Strategy interface for computing the final price of an order line.
 * Implementations encapsulate different pricing algorithms
 * (standard, member discount, promotional, etc.).
 */
public interface PricingStrategy {

    /**
     * Calculate the final price for a given unit price and quantity.
     *
     * @param unitPrice the per-unit price of the product
     * @param quantity  the number of units ordered
     * @return the computed total price for this line
     */
    BigDecimal calculateFinalPrice(BigDecimal unitPrice, int quantity);

    /**
     * @return a human-readable name identifying this strategy
     */
    String getStrategyName();
}
