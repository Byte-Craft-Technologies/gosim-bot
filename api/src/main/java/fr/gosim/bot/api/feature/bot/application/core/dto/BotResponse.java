package fr.gosim.bot.api.feature.bot.application.core.dto;

import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;

import java.time.LocalDateTime;
import java.util.UUID;

public record BotResponse(UUID id, String name, LocalDateTime createdAt) {

    public static BotResponse from(Bot bot) {
        return new BotResponse(bot.getId(), bot.getName(), bot.getCreatedAt());
    }
}
