package com.redwoodrp.api.web;

import com.redwoodrp.api.dto.StoreDtos.CheckoutRequest;
import com.redwoodrp.api.dto.StoreDtos.OrderDto;
import com.redwoodrp.api.security.AuthenticatedUser;
import com.redwoodrp.api.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    OrderDto checkout(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(user.id(), request);
    }

    @GetMapping
    List<OrderDto> myOrders(@AuthenticationPrincipal AuthenticatedUser user) {
        return orderService.myOrders(user.id());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@orderService.canAccess(authentication, #id)")
    OrderDto order(Authentication authentication, @PathVariable UUID id) {
        return orderService.getAccessible(authentication, id);
    }
}
