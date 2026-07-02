package city.horizonrp.api.repository;

import city.horizonrp.api.domain.SupportTicket;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    /**
     * Ownership scoping baked into the repository query (BOLA defense in
     * depth): a regular user can only ever load rows WHERE user_id = theirs.
     * Staff use the unscoped finders below via /api/staff/** endpoints.
     * The owning user is join-fetched because every ticket DTO includes it.
     */
    @EntityGraph(attributePaths = "user")
    Optional<SupportTicket> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = "user")
    List<SupportTicket> findByUserIdOrderByUpdatedAtDesc(Long userId);

    @EntityGraph(attributePaths = "user")
    List<SupportTicket> findAllByOrderByUpdatedAtDesc();

    @EntityGraph(attributePaths = "user")
    List<SupportTicket> findByStatusOrderByUpdatedAtDesc(SupportTicket.Status status);

    @Override
    @EntityGraph(attributePaths = "user")
    Optional<SupportTicket> findById(Long id);
}
