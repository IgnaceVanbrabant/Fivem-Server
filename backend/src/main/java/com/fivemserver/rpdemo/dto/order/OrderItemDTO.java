package com.fivemserver.rpdemo.dto.order;

import com.fivemserver.rpdemo.domain.OrderItem;

public record OrderItemDTO(
        Long id,
        Long storeItemId,
        String name,
        long unitPriceCents,
        int quantity
) {
    public static OrderItemDTO from(OrderItem oi) {
        return new OrderItemDTO(
                oi.getId(),
                oi.getStoreItem() != null ? oi.getStoreItem().getId() : null,
                oi.getItemNameSnapshot(),
                oi.getUnitPriceCents(),
                oi.getQuantity()
        );
    }
}
