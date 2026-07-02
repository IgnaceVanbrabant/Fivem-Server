package com.redwoodrp.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class TicketDtos {
    private TicketDtos() {
    }

    public record CreateTicketRequest(
            @NotBlank @Size(min = 4, max = 160) String subject,
            @NotBlank @Size(min = 1, max = 4000) String body) {
    }

    public record SendMessageRequest(@NotBlank @Size(min = 1, max = 4000) String body) {
    }

    public record UpdateTicketStatusRequest(
            @Pattern(regexp = "open|pending|closed") String status) {
    }

    public record MessageDto(
            UUID id,
            UUID senderId,
            String senderDisplayName,
            boolean staffMessage,
            String body,
            Instant createdAt) {
    }

    public record TicketDto(
            UUID id,
            UUID userId,
            String userDisplayName,
            String subject,
            String status,
            List<MessageDto> messages) {
    }
}
