package city.horizonrp.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import city.horizonrp.api.domain.Order;
import city.horizonrp.api.domain.Role;
import city.horizonrp.api.domain.StoreCategory;
import city.horizonrp.api.domain.StoreItem;
import city.horizonrp.api.domain.User;
import city.horizonrp.api.dto.OrderDtos.CheckoutLine;
import city.horizonrp.api.dto.OrderDtos.CheckoutRequest;
import city.horizonrp.api.repository.OrderRepository;
import city.horizonrp.api.repository.StoreItemRepository;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.exception.NotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final AuthenticatedUser BUYER = new AuthenticatedUser(1L, "buyer", List.of(Role.USER));
    private static final AuthenticatedUser OTHER = new AuthenticatedUser(2L, "other", List.of(Role.USER));
    private static final AuthenticatedUser STAFF = new AuthenticatedUser(3L, "staff", List.of(Role.USER, Role.STAFF));

    @Mock private OrderRepository orderRepository;
    @Mock private StoreItemRepository storeItemRepository;
    @Mock private UserService userService;

    @InjectMocks private OrderService orderService;

    @Test
    void checkout_computesTotalFromDatabasePrices_notClientInput() {
        User buyer = new User();
        buyer.setId(BUYER.id());
        when(userService.getById(BUYER.id())).thenReturn(buyer);

        StoreItem car = item(5L, "Sultan Classic", 2499);
        StoreItem bat = item(6L, "Engraved Bat", 499);
        when(storeItemRepository.findByIdAndActiveTrue(5L)).thenReturn(Optional.of(car));
        when(storeItemRepository.findByIdAndActiveTrue(6L)).thenReturn(Optional.of(bat));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.checkout(BUYER, new CheckoutRequest(List.of(
                new CheckoutLine(5L, 1), new CheckoutLine(6L, 2))));

        assertThat(order.getTotalCents()).isEqualTo(2499 + 2 * 499);
        assertThat(order.getStatus()).isEqualTo(Order.Status.PAID);
        assertThat(order.getPaymentRef()).startsWith("MOCK-");
        assertThat(order.getItems()).hasSize(2);
        // Snapshot fields copied from the catalog row.
        assertThat(order.getItems().get(0).getItemName()).isEqualTo("Sultan Classic");
        assertThat(order.getItems().get(0).getUnitPriceCents()).isEqualTo(2499);
    }

    @Test
    void checkout_rejectsUnknownOrInactiveItems() {
        User buyer = new User();
        buyer.setId(BUYER.id());
        when(userService.getById(BUYER.id())).thenReturn(buyer);
        when(storeItemRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.checkout(BUYER,
                new CheckoutRequest(List.of(new CheckoutLine(99L, 1)))))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getForUser_returns404StyleNotFound_forForeignOrder() {
        // BOLA regression: the ownership-scoped finder returns empty for a
        // non-owner, so the caller learns nothing about the order's existence.
        when(orderRepository.findByIdAndUserId(42L, OTHER.id())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getForUser(OTHER, 42L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getForUser_allowsOwner() {
        Order order = new Order();
        order.setId(42L);
        when(orderRepository.findByIdAndUserId(42L, BUYER.id())).thenReturn(Optional.of(order));

        assertThat(orderService.getForUser(BUYER, 42L)).isSameAs(order);
    }

    @Test
    void getForUser_allowsStaffOnAnyOrder() {
        Order order = new Order();
        order.setId(42L);
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        assertThat(orderService.getForUser(STAFF, 42L)).isSameAs(order);
    }

    private StoreItem item(long id, String name, long priceCents) {
        StoreItem item = new StoreItem();
        item.setId(id);
        item.setName(name);
        item.setPriceCents(priceCents);
        item.setItemType(StoreItem.ItemType.CAR);
        item.setCategory(new StoreCategory());
        return item;
    }
}
