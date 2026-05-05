package fr.gosim.bot.api.feature.chat.adapter.in.web;

import fr.gosim.bot.api.feature.chat.application.core.dto.MessageDto;

import java.time.LocalDateTime;
import java.util.UUID;

public record WidgetMessage(UUID id, String role, String content, LocalDateTime timestamp) {
    static WidgetMessage from(MessageDto dto) {
        return new WidgetMessage(dto.id(), dto.role().name().toLowerCase(), dto.content(), dto.createdAt());
    }
}
