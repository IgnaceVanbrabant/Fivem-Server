package city.horizonrp.api.repository;

import city.horizonrp.api.domain.Order;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Ownership is part of the query itself (WHERE user_id = :userId), not
     * just a controller-level check — BOLA defense in depth.
     */
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}
