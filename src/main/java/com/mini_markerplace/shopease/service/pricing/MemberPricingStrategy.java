package com.mini_markerplace.shopease.service.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Member pricing strategy — applies a 5 % loyalty discount.
 * Final price = unitPrice × quantity × 0.95.
 */
@Component("memberPricing")
public class MemberPricingStrategy implements PricingStrategy {

    private static final BigDecimal DISCOUNT_FACTOR = new BigDecimal("0.95");

    @Override
    public BigDecimal calculateFinalPrice(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).multiply(DISCOUNT_FACTOR);
    }

    @Override
    public String getStrategyName() {
        return "MEMBER_5PCT";
    }
}
