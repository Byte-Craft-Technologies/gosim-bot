package fr.gosim.bot.api.feature.bot.application.port.in;

import fr.gosim.bot.api.feature.bot.application.BotUseCase;
import fr.gosim.bot.api.feature.bot.application.core.BotCoreService;
import fr.gosim.bot.api.feature.bot.application.core.dto.BotResponse;
import fr.gosim.bot.api.feature.bot.application.core.dto.CreateBotRequest;
import fr.gosim.bot.api.feature.bot.application.port.out.BotDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BotPort implements BotUseCase {

    private final BotCoreService botCoreService;

    public BotPort(BotDao botDao) {
        this.botCoreService = new BotCoreService(botDao);
    }

    @Override
    public BotResponse create(CreateBotRequest request) {
        return botCoreService.create(request);
    }

    @Override
    public BotResponse getById(UUID botId) {
        return botCoreService.getById(botId);
    }

    @Override
    public List<BotResponse> getAll() {
        return botCoreService.getAll();
    }
}
