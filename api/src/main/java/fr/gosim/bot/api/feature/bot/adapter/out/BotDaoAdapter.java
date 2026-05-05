package fr.gosim.bot.api.feature.bot.adapter.out;

import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;
import fr.gosim.bot.api.feature.bot.application.port.out.BotDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BotDaoAdapter implements BotDao {

    private final BotJpaRepository repository;

    @Override
    public Bot save(Bot bot) {
        return repository.save(bot);
    }

    @Override
    public Optional<Bot> findById(UUID id) {
        return repository.findById(id);
    }

    @Override
    public List<Bot> findAll() {
        return repository.findAll();
    }
}
