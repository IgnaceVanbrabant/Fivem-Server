package com.redwoodrp.api.service;

import com.redwoodrp.api.domain.AppUser;
import com.redwoodrp.api.domain.OrderEntity;
import com.redwoodrp.api.domain.OrderItem;
import com.redwoodrp.api.domain.StoreItem;
import com.redwoodrp.api.dto.StoreDtos.CheckoutLineRequest;
import com.redwoodrp.api.dto.StoreDtos.CheckoutRequest;
import com.redwoodrp.api.dto.StoreDtos.OrderDto;
import com.redwoodrp.api.repository.OrderRepository;
import com.redwoodrp.api.repository.StoreItemRepository;
import com.redwoodrp.api.repository.UserRepository;
import com.redwoodrp.api.security.AuthenticatedUser;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final StoreItemRepository storeItemRepository;
    private final UserRepository userRepository;
    private final DtoMapper mapper;

    public OrderService(
            OrderRepository orderRepository,
            StoreItemRepository storeItemRepository,
            UserRepository userRepository,
            DtoMapper mapper) {
        this.orderRepository = orderRepository;
        this.storeItemRepository = storeItemRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Transactional
    public OrderDto checkout(UUID userId, CheckoutRequest request) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        OrderEntity order = new OrderEntity(user);
        for (CheckoutLineRequest line : request.items()) {
            StoreItem item = storeItemRepository.findById(line.itemId())
                    .filter(StoreItem::isActive)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid store item"));
            order.addItem(new OrderItem(item, line.quantity()));
        }
        // Demo checkout only: a real Tebex flow would create pending orders and confirm via signed webhook.
        order.markPaidMock();
        return mapper.toOrderDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderDto> myOrders(UUID userId) {
        return orderRepository.findAllByUserIdOrderByIdDesc(userId).stream().map(mapper::toOrderDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getForUser(UUID userId, UUID orderId) {
        OrderEntity order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AccessDeniedException("Order not accessible"));
        return mapper.toOrderDto(order);
    }

    @Transactional(readOnly = true)
    public OrderDto getAccessible(Authentication authentication, UUID orderId) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STAFF")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
        OrderEntity order = staff
                ? orderRepository.findById(orderId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"))
                : orderRepository.findByIdAndUserId(orderId, principal.id())
                        .orElseThrow(() -> new AccessDeniedException("Order not accessible"));
        return mapper.toOrderDto(order);
    }

    @Transactional(readOnly = true)
    public boolean canAccess(Authentication authentication, UUID orderId) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STAFF")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
        return staff || orderRepository.existsByIdAndUserId(orderId, principal.id());
    }
}
