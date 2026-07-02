package com.fivemserver.rpdemo.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Checkout request. The client sends item ids + quantities only — prices and
 * totals are computed server-side from the catalogue, never trusted from the
 * client (prevents price tampering / mass assignment).
 */
public record CreateOrderRequest(
        @NotEmpty @Valid List<Line> items
) {
    public record Line(
            @NotNull Long storeItemId,
            @Min(1) @Max(99) int quantity
    ) {
    }
}
