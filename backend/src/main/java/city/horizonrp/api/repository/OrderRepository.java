package city.horizonrp.api.repository;

import city.horizonrp.api.domain.Order;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Ownership is part of the query itself (WHERE user_id = :userId), not
     * just a controller-level check — BOLA defense in depth.
     * Line items are join-fetched since every order DTO includes them.
     */
    @EntityGraph(attributePaths = "items")
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = "items")
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<Order> findById(Long id);
}
