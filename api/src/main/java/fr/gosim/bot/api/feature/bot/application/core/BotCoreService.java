package fr.gosim.bot.api.feature.bot.application.core;

import fr.gosim.bot.api.feature.bot.application.core.dto.BotResponse;
import fr.gosim.bot.api.feature.bot.application.core.dto.CreateBotRequest;
import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;
import fr.gosim.bot.api.feature.bot.application.port.out.BotDao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BotCoreService {

    private final BotDao botDao;

    public BotCoreService(BotDao botDao) {
        this.botDao = botDao;
    }

    public BotResponse create(CreateBotRequest request) {
        Bot bot = Bot.builder()
                .name(request.name())
                .createdAt(LocalDateTime.now())
                .build();
        return BotResponse.from(botDao.save(bot));
    }

    public BotResponse getById(UUID botId) {
        return botDao.findById(botId)
                .map(BotResponse::from)
                .orElseThrow(() -> new RuntimeException("Bot not found: " + botId));
    }

    public List<BotResponse> getAll() {
        return botDao.findAll().stream().map(BotResponse::from).toList();
    }
}
