package com.fivemserver.rpdemo.repository;

import com.fivemserver.rpdemo.domain.SupportTicket;
import com.fivemserver.rpdemo.domain.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    /**
     * Ownership-scoped lookup for the user-facing API. The {@code WHERE
     * user_id = :userId} predicate is enforced in the query itself, so a
     * normal user cannot retrieve another user's ticket via direct id
     * manipulation regardless of the controller code.
     */
    Optional<SupportTicket> findByIdAndUser_Id(Long id, Long userId);

    List<SupportTicket> findByUser_IdOrderByUpdatedAtDesc(Long userId);

    // ---- Staff-only queries (guarded by hasRole('STAFF') at the endpoint) ----
    List<SupportTicket> findAllByOrderByUpdatedAtDesc();

    List<SupportTicket> findByStatusOrderByUpdatedAtDesc(TicketStatus status);
}
