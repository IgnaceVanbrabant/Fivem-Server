package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.domain.Order;
import com.fivemserver.rpdemo.domain.OrderItem;
import com.fivemserver.rpdemo.domain.OrderStatus;
import com.fivemserver.rpdemo.domain.StoreItem;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.dto.order.CreateOrderRequest;
import com.fivemserver.rpdemo.dto.order.OrderDTO;
import com.fivemserver.rpdemo.exception.BadRequestException;
import com.fivemserver.rpdemo.exception.NotFoundException;
import com.fivemserver.rpdemo.repository.OrderRepository;
import com.fivemserver.rpdemo.repository.StoreItemRepository;
import com.fivemserver.rpdemo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final StoreItemRepository storeItemRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        StoreItemRepository storeItemRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.storeItemRepository = storeItemRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates an order for the authenticated user. Prices and the total are
     * computed server-side from the catalogue — the client never supplies
     * money amounts. This is a MOCK checkout: the order starts PENDING and is
     * marked PAID by the (stubbed) Tebex webhook.
     */
    @Transactional
    public OrderDTO createOrder(Long userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setCurrency("USD");

        long total = 0;
        for (CreateOrderRequest.Line line : request.items()) {
            StoreItem item = storeItemRepository.findById(line.storeItemId())
                    .filter(StoreItem::isActive)
                    .orElseThrow(() -> new BadRequestException(
                            "Item " + line.storeItemId() + " is unavailable"));

            OrderItem orderItem = new OrderItem();
            orderItem.setStoreItem(item);
            orderItem.setItemNameSnapshot(item.getName());
            orderItem.setUnitPriceCents(item.getPriceCents());
            orderItem.setQuantity(line.quantity());
            order.addItem(orderItem);

            total += item.getPriceCents() * (long) line.quantity();
        }
        order.setTotalCents(total);
        // Reference the mock payment gateway would echo back on its webhook.
        order.setPaymentReference("mock_" + UUID.randomUUID().toString().replace("-", ""));

        orderRepository.save(order);
        return OrderDTO.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> listMyOrders(Long userId) {
        return orderRepository.findByUser_IdOrderByCreatedAtDesc(userId).stream()
                .map(OrderDTO::from)
                .toList();
    }

    /**
     * Object-level authorization: the repository query is scoped to
     * {@code user_id = :userId}. A user requesting someone else's order id
     * simply gets a 404 (existence not leaked). Staff use a separate method.
     */
    @Transactional(readOnly = true)
    public OrderDTO getMyOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        return OrderDTO.from(order);
    }

    /** Marks an order paid — invoked only by the webhook handler. */
    @Transactional
    public void markPaidByReference(String paymentReference) {
        orderRepository.findAll().stream()
                .filter(o -> paymentReference.equals(o.getPaymentReference()))
                .findFirst()
                .ifPresent(o -> o.setStatus(OrderStatus.PAID));
    }
}
