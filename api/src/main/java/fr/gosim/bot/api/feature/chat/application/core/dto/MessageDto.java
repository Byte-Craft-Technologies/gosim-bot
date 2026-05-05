package fr.gosim.bot.api.feature.chat.application.core.dto;

import fr.gosim.bot.api.feature.chat.application.core.entity.Message;
import fr.gosim.bot.api.feature.chat.application.core.entity.MessageRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageDto(UUID id, MessageRole role, String content, LocalDateTime createdAt) {

    public static MessageDto from(Message message) {
        return new MessageDto(message.getId(), message.getRole(), message.getContent(), message.getCreatedAt());
    }
}
