package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.domain.ItemKind;
import com.fivemserver.rpdemo.domain.Order;
import com.fivemserver.rpdemo.domain.StoreItem;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.dto.order.CreateOrderRequest;
import com.fivemserver.rpdemo.dto.order.OrderDTO;
import com.fivemserver.rpdemo.exception.NotFoundException;
import com.fivemserver.rpdemo.repository.OrderRepository;
import com.fivemserver.rpdemo.repository.StoreItemRepository;
import com.fivemserver.rpdemo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private StoreItemRepository storeItemRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_computesTotalServerSide_ignoringClientPrices() {
        User user = new User();
        user.setUsername("player");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        StoreItem item = new StoreItem();
        item.setKind(ItemKind.car);
        item.setName("Coastline GT");
        item.setPriceCents(2499);
        item.setActive(true);
        when(storeItemRepository.findById(7L)).thenReturn(Optional.of(item));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateOrderRequest req = new CreateOrderRequest(List.of(new CreateOrderRequest.Line(7L, 2)));
        OrderDTO dto = orderService.createOrder(1L, req);

        // 2499 * 2 — computed from the catalogue, not from any client input.
        assertThat(dto.totalCents()).isEqualTo(4998);
        assertThat(dto.status()).isEqualTo("PENDING");
        assertThat(dto.items()).hasSize(1);
    }

    @Test
    void getMyOrder_throwsNotFound_whenNotOwnedByUser() {
        // Ownership-scoped query returns empty for a foreign order id.
        when(orderRepository.findByIdAndUser_Id(99L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getMyOrder(2L, 99L))
                .isInstanceOf(NotFoundException.class);
    }
}
