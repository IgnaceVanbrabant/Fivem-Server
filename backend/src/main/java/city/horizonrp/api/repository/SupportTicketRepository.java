package city.horizonrp.api.repository;

import city.horizonrp.api.domain.SupportTicket;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    /**
     * Ownership scoping baked into the repository query (BOLA defense in
     * depth): a regular user can only ever load rows WHERE user_id = theirs.
     * Staff use the unscoped finders below via /api/staff/** endpoints.
     */
    Optional<SupportTicket> findByIdAndUserId(Long id, Long userId);

    List<SupportTicket> findByUserIdOrderByUpdatedAtDesc(Long userId);

    List<SupportTicket> findAllByOrderByUpdatedAtDesc();

    List<SupportTicket> findByStatusOrderByUpdatedAtDesc(SupportTicket.Status status);
}
