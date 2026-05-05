package fr.gosim.bot.api.feature.bot.application.port.out;

import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BotDao {
    Bot save(Bot bot);
    Optional<Bot> findById(UUID id);
    List<Bot> findAll();
}
