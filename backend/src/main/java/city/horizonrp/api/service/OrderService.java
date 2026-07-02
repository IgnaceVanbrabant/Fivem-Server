package city.horizonrp.api.service;

import city.horizonrp.api.domain.Order;
import city.horizonrp.api.domain.OrderItem;
import city.horizonrp.api.domain.StoreItem;
import city.horizonrp.api.dto.OrderDtos.CheckoutRequest;
import city.horizonrp.api.repository.OrderRepository;
import city.horizonrp.api.repository.StoreItemRepository;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.exception.NotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final StoreItemRepository storeItemRepository;
    private final UserService userService;

    public OrderService(OrderRepository orderRepository, StoreItemRepository storeItemRepository,
                        UserService userService) {
        this.orderRepository = orderRepository;
        this.storeItemRepository = storeItemRepository;
        this.userService = userService;
    }

    /**
     * MOCK CHECKOUT — this is a portfolio/demo site, so no real money moves.
     * The order is created and immediately marked PAID with a fake payment
     * reference. A production integration would instead:
     *   1. create the order as PENDING,
     *   2. create a Tebex basket and redirect the player to Tebex checkout,
     *   3. mark the order PAID from the signed /api/webhooks/tebex callback
     *      (see WebhookController — signature verification is stubbed there).
     */
    @Transactional
    public Order checkout(AuthenticatedUser actor, CheckoutRequest request) {
        Order order = new Order();
        order.setUser(userService.getById(actor.id()));

        long total = 0;
        for (var line : request.lines()) {
            // Price ALWAYS comes from the database, never from the client.
            StoreItem item = storeItemRepository.findByIdAndActiveTrue(line.itemId())
                    .orElseThrow(() -> new NotFoundException("Store item not found."));
            OrderItem orderItem = new OrderItem();
            orderItem.setStoreItem(item);
            orderItem.setItemName(item.getName());
            orderItem.setUnitPriceCents(item.getPriceCents());
            orderItem.setQuantity(line.quantity());
            order.addItem(orderItem);
            total += item.getPriceCents() * line.quantity();
        }
        order.setTotalCents(total);
        order.setStatus(Order.Status.PAID); // mock payment success
        order.setPaymentRef("MOCK-" + UUID.randomUUID());
        return orderRepository.save(order);
    }

    /** Owner-scoped listing: WHERE user_id = :authenticatedUserId in the query itself. */
    @Transactional(readOnly = true)
    public List<Order> listOwn(AuthenticatedUser actor) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(actor.id());
    }

    /**
     * BOLA check: a regular user can only resolve an order through the
     * ownership-scoped query. Staff may fetch any order (and that access is
     * a separate, audited staff path). Non-owned orders return 404, not 403,
     * to avoid confirming their existence.
     */
    @Transactional(readOnly = true)
    public Order getForUser(AuthenticatedUser actor, long orderId) {
        if (actor.isStaff()) {
            return orderRepository.findById(orderId)
                    .orElseThrow(() -> new NotFoundException("Order not found."));
        }
        return orderRepository.findByIdAndUserId(orderId, actor.id())
                .orElseThrow(() -> new NotFoundException("Order not found."));
    }
}
