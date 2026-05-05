package fr.gosim.bot.api.feature.chat.adapter.out;

import fr.gosim.bot.api.feature.chat.application.core.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MessageJpaRepository extends JpaRepository<Message, UUID> {}
