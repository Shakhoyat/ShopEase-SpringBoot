package com.mini_markerplace.shopease.service.pricing;

import com.mini_markerplace.shopease.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Context class that resolves the appropriate {@link PricingStrategy}
 * for a given buyer at runtime.
 * <p>
 * Extensible: inspect buyer tier, promo codes, etc.
 */
@Service
@RequiredArgsConstructor
public class PricingContext {

    @Qualifier("standardPricing")
    private final PricingStrategy standard;

    @Qualifier("memberPricing")
    private final PricingStrategy member;

    /**
     * Resolve the pricing strategy for the given buyer.
     * Currently returns the standard strategy; extend to check
     * buyer loyalty tier, active promotions, etc.
     *
     * @param buyer the user placing the order
     * @return the selected {@link PricingStrategy}
     */
    public PricingStrategy resolve(User buyer) {
        // Extensible: check buyer tier, promo codes, etc.
        return standard;
    }
}
