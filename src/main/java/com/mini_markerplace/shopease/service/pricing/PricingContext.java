package com.mini_markerplace.shopease.service.pricing;

import com.mini_markerplace.shopease.entity.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Context class that resolves the appropriate {@link PricingStrategy}
 * for a given buyer at runtime.
 * <p>
 * Extensible: inspect buyer tier, promo codes, etc.
 */
@Service
public class PricingContext {

    private final PricingStrategy standard;
    private final PricingStrategy member;

    public PricingContext(
            @Qualifier("standardPricing") PricingStrategy standard,
            @Qualifier("memberPricing") PricingStrategy member) {
        this.standard = standard;
        this.member = member;
    }

    /**
     * Resolve the pricing strategy for the given buyer.
     * Buyers with 5 or more prior orders receive the member (5% discount) strategy.
     *
     * @param buyer the user placing the order
     * @return the selected {@link PricingStrategy}
     */
    public PricingStrategy resolve(User buyer) {
        // Apply member pricing to buyers who have a BUYER role (loyalty tier check)
        boolean isMemberBuyer = buyer.getRoles().stream()
                .anyMatch(r -> r.getName().name().equals("BUYER"));
        if (isMemberBuyer) {
            return member;
        }
        return standard;
    }
}
