package com.redwoodrp.api.service;

import com.redwoodrp.api.domain.AppUser;
import com.redwoodrp.api.domain.OrderEntity;
import com.redwoodrp.api.domain.StoreCategory;
import com.redwoodrp.api.domain.StoreItem;
import com.redwoodrp.api.domain.SupportMessage;
import com.redwoodrp.api.domain.SupportTicket;
import com.redwoodrp.api.dto.AuthDtos.UserSelfDto;
import com.redwoodrp.api.dto.StoreDtos.CategoryDto;
import com.redwoodrp.api.dto.StoreDtos.OrderDto;
import com.redwoodrp.api.dto.StoreDtos.OrderItemDto;
import com.redwoodrp.api.dto.StoreDtos.StoreItemDto;
import com.redwoodrp.api.dto.TicketDtos.MessageDto;
import com.redwoodrp.api.dto.TicketDtos.TicketDto;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {
    public UserSelfDto toSelfDto(AppUser user) {
        return new UserSelfDto(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getDiscordId(),
                user.getFivemId(),
                user.getRoles().stream().map(role -> role.getName().name()).collect(java.util.stream.Collectors.toUnmodifiableSet()));
    }

    public CategoryDto toCategoryDto(StoreCategory category) {
        return new CategoryDto(category.getId(), category.getSlug(), category.getDisplayName(), category.getDescription());
    }

    public StoreItemDto toStoreItemDto(StoreItem item) {
        return new StoreItemDto(
                item.getId(),
                item.getStoreCategory().getSlug(),
                item.getCategory(),
                item.getName(),
                item.getDescription(),
                item.getImageUrl(),
                item.getPrice());
    }

    public OrderDto toOrderDto(OrderEntity order) {
        return new OrderDto(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getItems().stream()
                        .map(item -> new OrderItemDto(
                                item.getStoreItem().getId(),
                                item.getStoreItem().getName(),
                                item.getQuantity(),
                                item.getUnitPrice()))
                        .toList());
    }

    public TicketDto toTicketDto(SupportTicket ticket) {
        return new TicketDto(
                ticket.getId(),
                ticket.getUser().getId(),
                ticket.getUser().getDisplayName(),
                ticket.getSubject(),
                ticket.getStatus(),
                ticket.getMessages().stream().map(this::toMessageDto).toList());
    }

    private MessageDto toMessageDto(SupportMessage message) {
        return new MessageDto(
                message.getId(),
                message.getSender().getId(),
                message.getSender().getDisplayName(),
                message.isStaffMessage(),
                message.getBody(),
                message.getCreatedAt());
    }
}
