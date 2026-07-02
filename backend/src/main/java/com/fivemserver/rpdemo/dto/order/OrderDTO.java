package com.fivemserver.rpdemo.dto.order;

import com.fivemserver.rpdemo.domain.Order;

import java.time.Instant;
import java.util.List;

public record OrderDTO(
        Long id,
        String status,
        long totalCents,
        String currency,
        String paymentReference,
        List<OrderItemDTO> items,
        Instant createdAt
) {
    public static OrderDTO from(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getStatus().name(),
                order.getTotalCents(),
                order.getCurrency(),
                order.getPaymentReference(),
                order.getItems().stream().map(OrderItemDTO::from).toList(),
                order.getCreatedAt()
        );
    }
}
