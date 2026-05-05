package fr.gosim.bot.api.feature.chat.application.core;

import fr.gosim.bot.api.feature.chat.application.core.dto.ChatResponse;
import fr.gosim.bot.api.feature.chat.application.core.dto.InitResponse;
import fr.gosim.bot.api.feature.chat.application.core.dto.MessageDto;
import fr.gosim.bot.api.feature.chat.application.core.entity.*;
import fr.gosim.bot.api.feature.chat.application.port.out.ChatDao;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ChatCoreService {

    private final ChatClient chatClient;
    private final ChatDao chatDao;
    private final RagSearchCoreService ragSearchService;

    public ChatCoreService(ChatClient chatClient, ChatDao chatDao,
                           EmbeddingModel embeddingModel, JdbcTemplate jdbcTemplate) {
        this.chatClient = chatClient;
        this.chatDao = chatDao;
        this.ragSearchService = new RagSearchCoreService(embeddingModel, jdbcTemplate);
    }

    public ChatResponse ask(UUID botId, String sessionId, String query) {
        ConversationKey key = new ConversationKey(botId, sessionId);
        Conversation conversation = chatDao.findOrCreate(key);

        List<String> context = ragSearchService.search(botId, query, 5, 0.7);
        String systemPrompt = buildSystemPrompt(context);

        List<org.springframework.ai.chat.messages.Message> history = buildHistory(conversation);
        history.addFirst(new SystemMessage(systemPrompt));
        history.add(new UserMessage(query));

        String response = chatClient.prompt(new Prompt(history)).call().content();

        Message userMsg = persist(botId, sessionId, MessageRole.USER, query);
        Message botMsg = persist(botId, sessionId, MessageRole.BOT, response);

        conversation.setLastActivity(LocalDateTime.now());
        chatDao.save(conversation);

        return new ChatResponse(MessageDto.from(userMsg), MessageDto.from(botMsg));
    }

    public InitResponse init(UUID botId, String sessionId) {
        ConversationKey key = new ConversationKey(botId, sessionId);
        Conversation conversation = chatDao.findOrCreate(key);
        List<MessageDto> messages = conversation.getMessages().stream()
                .map(MessageDto::from)
                .toList();
        return new InitResponse(messages);
    }

    private String buildSystemPrompt(List<String> context) {
        if (context.isEmpty()) {
            return "You are a helpful assistant. Answer the user's questions concisely and in the same language as the question.";
        }
        String contextText = context.stream().collect(Collectors.joining("\n\n"));
        return "You are a helpful assistant. Use the following context to answer the user's question. " +
               "If the answer is not in the context, say you don't have that information. " +
               "Always respond in the same language as the user's question.\n\nContext:\n" + contextText;
    }

    private List<org.springframework.ai.chat.messages.Message> buildHistory(Conversation conversation) {
        List<Message> all = conversation.getMessages();
        int start = Math.max(0, all.size() - 10);
        List<org.springframework.ai.chat.messages.Message> history = new ArrayList<>();
        for (int i = start; i < all.size(); i++) {
            Message m = all.get(i);
            if (m.getRole() == MessageRole.USER) {
                history.add(new UserMessage(m.getContent()));
            } else {
                history.add(new AssistantMessage(m.getContent()));
            }
        }
        return history;
    }

    private Message persist(UUID botId, String sessionId, MessageRole role, String content) {
        Message msg = Message.builder()
                .botId(botId)
                .sessionId(sessionId)
                .role(role)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build();
        chatDao.saveMessage(msg);
        return msg;
    }
}
