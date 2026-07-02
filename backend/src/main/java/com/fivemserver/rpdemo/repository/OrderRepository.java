package com.fivemserver.rpdemo.repository;

import com.fivemserver.rpdemo.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Ownership-scoped lookup. The {@code userId} predicate is baked into the
     * query so a normal user physically cannot load another user's order by
     * manipulating the id in the URL — this is the primary BOLA guard,
     * independent of any controller/service-layer check.
     */
    Optional<Order> findByIdAndUser_Id(Long id, Long userId);

    List<Order> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
