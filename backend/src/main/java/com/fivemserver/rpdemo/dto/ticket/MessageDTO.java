package com.fivemserver.rpdemo.dto.ticket;

import com.fivemserver.rpdemo.domain.SupportMessage;

import java.time.Instant;

public record MessageDTO(
        Long id,
        Long senderId,
        String senderName,
        boolean fromStaff,
        String body,
        Instant createdAt
) {
    public static MessageDTO from(SupportMessage m) {
        String name = m.getSender().getDisplayName() != null
                ? m.getSender().getDisplayName()
                : m.getSender().getUsername();
        return new MessageDTO(
                m.getId(),
                m.getSender().getId(),
                name,
                m.isFromStaff(),
                m.getBody(),
                m.getCreatedAt()
        );
    }
}
