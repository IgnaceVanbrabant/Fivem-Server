package city.horizonrp.api.repository;

import city.horizonrp.api.domain.SupportMessage;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportMessageRepository extends JpaRepository<SupportMessage, Long> {

    @EntityGraph(attributePaths = "sender")
    List<SupportMessage> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
