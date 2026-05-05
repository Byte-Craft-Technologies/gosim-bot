package fr.gosim.bot.api.feature.bot.application;

import fr.gosim.bot.api.feature.bot.application.core.dto.BotResponse;
import fr.gosim.bot.api.feature.bot.application.core.dto.CreateBotRequest;

import java.util.List;
import java.util.UUID;

public interface BotUseCase {
    BotResponse create(CreateBotRequest request);
    BotResponse getById(UUID botId);
    List<BotResponse> getAll();
}
