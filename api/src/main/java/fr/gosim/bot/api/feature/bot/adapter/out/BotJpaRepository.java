package fr.gosim.bot.api.feature.bot.adapter.out;

import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BotJpaRepository extends JpaRepository<Bot, UUID> {}
