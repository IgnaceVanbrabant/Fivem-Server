package com.fivemserver.rpdemo.dto.ticket;

import com.fivemserver.rpdemo.domain.SupportTicket;

import java.time.Instant;
import java.util.List;

public record TicketDetailDTO(
        Long id,
        String subject,
        String status,
        Long ownerId,
        String ownerName,
        List<MessageDTO> messages,
        Instant createdAt,
        Instant updatedAt
) {
    public static TicketDetailDTO from(SupportTicket t) {
        String owner = t.getUser().getDisplayName() != null
                ? t.getUser().getDisplayName()
                : t.getUser().getUsername();
        return new TicketDetailDTO(
                t.getId(),
                t.getSubject(),
                t.getStatus().name(),
                t.getUser().getId(),
                owner,
                t.getMessages().stream().map(MessageDTO::from).toList(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
