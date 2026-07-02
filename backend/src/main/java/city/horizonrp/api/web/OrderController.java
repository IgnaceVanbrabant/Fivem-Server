package city.horizonrp.api.web;

import city.horizonrp.api.dto.OrderDtos.CheckoutRequest;
import city.horizonrp.api.dto.OrderDtos.OrderDto;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Checkout (mocked payment) and purchase history")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Mock checkout — prices resolved server-side, payment simulated")
    public OrderDto checkout(@AuthenticationPrincipal AuthenticatedUser actor,
                             @Valid @RequestBody CheckoutRequest request) {
        return OrderDto.from(orderService.checkout(actor, request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "The authenticated user's own orders")
    public List<OrderDto> myOrders(@AuthenticationPrincipal AuthenticatedUser actor) {
        return orderService.listOwn(actor).stream().map(OrderDto::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "One order — owner or staff only (object-level check in OrderService)")
    public OrderDto order(@AuthenticationPrincipal AuthenticatedUser actor, @PathVariable long id) {
        // BOLA: OrderService resolves via findByIdAndUserId for non-staff.
        return OrderDto.from(orderService.getForUser(actor, id));
    }
}
