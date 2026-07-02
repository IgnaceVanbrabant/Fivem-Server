package com.fivemserver.rpdemo.dto.ticket;

import com.fivemserver.rpdemo.domain.SupportTicket;

import java.time.Instant;

/** Ticket list row. Staff views additionally include the owner via ownerName. */
public record TicketSummaryDTO(
        Long id,
        String subject,
        String status,
        Long ownerId,
        String ownerName,
        int messageCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static TicketSummaryDTO from(SupportTicket t) {
        String owner = t.getUser().getDisplayName() != null
                ? t.getUser().getDisplayName()
                : t.getUser().getUsername();
        return new TicketSummaryDTO(
                t.getId(),
                t.getSubject(),
                t.getStatus().name(),
                t.getUser().getId(),
                owner,
                t.getMessages().size(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
