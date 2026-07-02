package com.redwoodrp.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class StoreDtos {
    private StoreDtos() {
    }

    public record CategoryDto(UUID id, String slug, String displayName, String description) {
    }

    public record StoreItemDto(
            UUID id,
            String categorySlug,
            String category,
            String name,
            String description,
            String imageUrl,
            BigDecimal price) {
    }

    public record CheckoutLineRequest(@NotNull UUID itemId, @Min(1) @Max(10) int quantity) {
    }

    public record CheckoutRequest(@NotEmpty List<@Valid CheckoutLineRequest> items) {
    }

    public record OrderItemDto(UUID itemId, String name, int quantity, BigDecimal unitPrice) {
    }

    public record OrderDto(UUID id, String status, BigDecimal totalAmount, List<OrderItemDto> items) {
    }
}
