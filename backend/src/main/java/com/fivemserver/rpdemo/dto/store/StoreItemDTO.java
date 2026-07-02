package com.fivemserver.rpdemo.dto.store;

import com.fivemserver.rpdemo.domain.StoreItem;

public record StoreItemDTO(
        Long id,
        String slug,
        String kind,
        String categorySlug,
        String name,
        String description,
        long priceCents,
        String currency,
        String imageUrl,
        Integer subscriptionPeriodDays
) {
    public static StoreItemDTO from(StoreItem i) {
        return new StoreItemDTO(
                i.getId(),
                i.getSlug(),
                i.getKind().name(),
                i.getCategory().getSlug(),
                i.getName(),
                i.getDescription(),
                i.getPriceCents(),
                i.getCurrency(),
                i.getImageUrl(),
                i.getSubscriptionPeriodDays()
        );
    }
}
