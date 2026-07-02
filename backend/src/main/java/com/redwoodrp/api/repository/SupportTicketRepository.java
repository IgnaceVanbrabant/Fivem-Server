package com.redwoodrp.api.repository;

import com.redwoodrp.api.domain.SupportTicket;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    List<SupportTicket> findAllByUserIdOrderByIdDesc(UUID userId);

    List<SupportTicket> findAllByStatusOrderByIdDesc(String status);

    List<SupportTicket> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"messages", "messages.sender", "user"})
    @Query("select t from SupportTicket t where t.id = :id")
    Optional<SupportTicket> findWithMessagesById(@Param("id") UUID id);

    @EntityGraph(attributePaths = {"messages", "messages.sender", "user"})
    @Query("select t from SupportTicket t where t.id = :id and t.user.id = :userId")
    Optional<SupportTicket> findWithMessagesByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    boolean existsByIdAndUserId(UUID id, UUID userId);
}
