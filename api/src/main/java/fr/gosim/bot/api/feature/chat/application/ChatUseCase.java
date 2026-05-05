package fr.gosim.bot.api.feature.chat.application;

import fr.gosim.bot.api.feature.chat.application.core.dto.ChatResponse;
import fr.gosim.bot.api.feature.chat.application.core.dto.InitResponse;

import java.util.UUID;

public interface ChatUseCase {
    ChatResponse ask(UUID botId, String sessionId, String query);
    InitResponse init(UUID botId, String sessionId);
}
