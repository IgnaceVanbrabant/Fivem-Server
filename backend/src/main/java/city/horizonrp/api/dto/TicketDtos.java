package city.horizonrp.api.dto;

import city.horizonrp.api.domain.SupportMessage;
import city.horizonrp.api.domain.SupportTicket;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class TicketDtos {

    private TicketDtos() {}

    public record CreateTicketRequest(
            @NotBlank @Size(min = 3, max = 200) String subject,
            @NotBlank @Size(min = 1, max = 4000) String message
    ) {}

    public record CreateMessageRequest(
            @NotBlank @Size(min = 1, max = 4000) String body
    ) {}

    public record UpdateTicketStatusRequest(
            @NotNull SupportTicket.Status status
    ) {}

    public record MessageDto(
            Long id,
            UserDtos.UserPublicDto sender,
            boolean fromStaff,
            String body,
            Instant createdAt
    ) {
        public static MessageDto from(SupportMessage m) {
            return new MessageDto(
                    m.getId(), UserDtos.UserPublicDto.from(m.getSender()),
                    m.isFromStaff(), m.getBody(), m.getCreatedAt());
        }
    }

    public record TicketSummaryDto(
            Long id,
            String subject,
            String status,
            UserDtos.UserPublicDto owner,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static TicketSummaryDto from(SupportTicket t) {
            return new TicketSummaryDto(
                    t.getId(), t.getSubject(), t.getStatus().name(),
                    UserDtos.UserPublicDto.from(t.getUser()),
                    t.getCreatedAt(), t.getUpdatedAt());
        }
    }

    public record TicketDetailDto(
            Long id,
            String subject,
            String status,
            UserDtos.UserPublicDto owner,
            Instant createdAt,
            Instant updatedAt,
            List<MessageDto> messages
    ) {
        public static TicketDetailDto from(SupportTicket t, List<SupportMessage> messages) {
            return new TicketDetailDto(
                    t.getId(), t.getSubject(), t.getStatus().name(),
                    UserDtos.UserPublicDto.from(t.getUser()),
                    t.getCreatedAt(), t.getUpdatedAt(),
                    messages.stream().map(MessageDto::from).toList());
        }
    }
}
