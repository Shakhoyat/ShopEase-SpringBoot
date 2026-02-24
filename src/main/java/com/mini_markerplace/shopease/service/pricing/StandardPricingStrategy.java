package com.mini_markerplace.shopease.service.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Standard pricing strategy — no discount applied.
 * Final price = unitPrice × quantity.
 */
@Component("standardPricing")
public class StandardPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateFinalPrice(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String getStrategyName() {
        return "STANDARD";
    }
}
