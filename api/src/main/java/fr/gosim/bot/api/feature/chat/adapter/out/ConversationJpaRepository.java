package fr.gosim.bot.api.feature.chat.adapter.out;

import fr.gosim.bot.api.feature.chat.application.core.entity.Conversation;
import fr.gosim.bot.api.feature.chat.application.core.entity.ConversationKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ConversationJpaRepository extends JpaRepository<Conversation, ConversationKey> {

    @Modifying
    @Query(value = """
            INSERT INTO conversations (bot_id, session_id, created_at, last_activity)
            VALUES (:botId, :sessionId, :now, :now)
            ON CONFLICT (bot_id, session_id) DO NOTHING
            """, nativeQuery = true)
    void insertIfNotExists(@Param("botId") UUID botId,
                           @Param("sessionId") String sessionId,
                           @Param("now") LocalDateTime now);
}
