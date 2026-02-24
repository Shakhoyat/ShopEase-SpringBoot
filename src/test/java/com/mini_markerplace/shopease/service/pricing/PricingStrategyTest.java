package com.mini_markerplace.shopease.service.pricing;

import com.mini_markerplace.shopease.entity.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Strategy Pattern pricing implementations.
 * No mocking is needed — strategies are pure functions.
 */
class PricingStrategyTest {

    @Test
    void standard_threeItemsAt100_returns300() {
        PricingStrategy strategy = new StandardPricingStrategy();

        BigDecimal result = strategy.calculateFinalPrice(
                new BigDecimal("100.00"), 3);

        assertEquals(new BigDecimal("300.00"), result);
        assertEquals("STANDARD", strategy.getStrategyName());
    }

    @Test
    void member_threeItemsAt100_returns285() {
        PricingStrategy strategy = new MemberPricingStrategy();

        BigDecimal result = strategy.calculateFinalPrice(
                new BigDecimal("100.00"), 3);

        // 300.00 × 0.95 = 285.0000
        assertEquals(0, new BigDecimal("285.0000").compareTo(result));
        assertEquals("MEMBER_5PCT", strategy.getStrategyName());
    }

    @Test
    void pricingContext_regularBuyer_resolvesStandardStrategy() {
        StandardPricingStrategy standard = new StandardPricingStrategy();
        MemberPricingStrategy member = new MemberPricingStrategy();
        PricingContext context = new PricingContext(standard, member);

        User buyer = new User();
        buyer.setUsername("regularbuyer");

        PricingStrategy resolved = context.resolve(buyer);

        assertNotNull(resolved);
        assertEquals("STANDARD", resolved.getStrategyName());
    }
}
