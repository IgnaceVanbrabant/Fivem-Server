package city.horizonrp.api.dto;

import city.horizonrp.api.domain.Order;
import city.horizonrp.api.domain.OrderItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {

    private OrderDtos() {}

    public record CheckoutLine(
            @NotNull Long itemId,
            @Min(1) @Max(10) int quantity
    ) {}

    public record CheckoutRequest(
            @NotEmpty @Size(max = 20) List<@Valid CheckoutLine> lines
    ) {}

    public record OrderItemDto(String itemName, long unitPriceCents, int quantity) {

        public static OrderItemDto from(OrderItem i) {
            return new OrderItemDto(i.getItemName(), i.getUnitPriceCents(), i.getQuantity());
        }
    }

    public record OrderDto(
            Long id,
            String status,
            long totalCents,
            String paymentRef,
            Instant createdAt,
            List<OrderItemDto> items
    ) {
        public static OrderDto from(Order o) {
            return new OrderDto(
                    o.getId(), o.getStatus().name(), o.getTotalCents(), o.getPaymentRef(),
                    o.getCreatedAt(),
                    o.getItems().stream().map(OrderItemDto::from).toList());
        }
    }
}
