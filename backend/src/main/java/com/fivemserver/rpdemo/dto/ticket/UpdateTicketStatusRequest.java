package com.fivemserver.rpdemo.dto.ticket;

import com.fivemserver.rpdemo.domain.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusRequest(
        @NotNull TicketStatus status
) {
}
