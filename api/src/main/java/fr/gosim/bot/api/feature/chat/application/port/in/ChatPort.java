package fr.gosim.bot.api.feature.chat.application.port.in;

import fr.gosim.bot.api.feature.chat.application.ChatUseCase;
import fr.gosim.bot.api.feature.chat.application.core.ChatCoreService;
import fr.gosim.bot.api.feature.chat.application.core.dto.ChatResponse;
import fr.gosim.bot.api.feature.chat.application.core.dto.InitResponse;
import fr.gosim.bot.api.feature.chat.application.port.out.ChatDao;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ChatPort implements ChatUseCase {

    private final ChatCoreService chatCoreService;

    public ChatPort(ChatClient chatClient, ChatDao chatDao,
                    EmbeddingModel embeddingModel, JdbcTemplate jdbcTemplate) {
        this.chatCoreService = new ChatCoreService(chatClient, chatDao, embeddingModel, jdbcTemplate);
    }

    @Override
    public ChatResponse ask(UUID botId, String sessionId, String query) {
        return chatCoreService.ask(botId, sessionId, query);
    }

    @Override
    public InitResponse init(UUID botId, String sessionId) {
        return chatCoreService.init(botId, sessionId);
    }
}
