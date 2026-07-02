package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.dto.order.CreateOrderRequest;
import com.fivemserver.rpdemo.dto.order.OrderDTO;
import com.fivemserver.rpdemo.security.AuthenticatedUser;
import com.fivemserver.rpdemo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Create (mock-checkout) an order for the current user")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDTO create(@AuthenticationPrincipal AuthenticatedUser principal,
                           @Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(principal.id(), request);
    }

    @Operation(summary = "List the current user's orders")
    @GetMapping
    public List<OrderDTO> myOrders(@AuthenticationPrincipal AuthenticatedUser principal) {
        return orderService.listMyOrders(principal.id());
    }

    @Operation(summary = "Get one of the current user's orders by id (object-level auth enforced)")
    @GetMapping("/{id}")
    public OrderDTO myOrder(@AuthenticationPrincipal AuthenticatedUser principal,
                            @PathVariable Long id) {
        // The service scopes the query to the authenticated user's id, so a
        // foreign order id returns 404 rather than another user's data.
        return orderService.getMyOrder(principal.id(), id);
    }
}
