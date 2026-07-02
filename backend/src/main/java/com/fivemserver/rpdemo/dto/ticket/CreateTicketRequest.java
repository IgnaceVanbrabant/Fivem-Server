package com.fivemserver.rpdemo.dto.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank @Size(max = 160) String subject,
        @NotBlank @Size(max = 5000) String body
) {
}
