package fr.gosim.bot.api.feature.chat.adapter.out;

import fr.gosim.bot.api.feature.chat.application.core.entity.Conversation;
import fr.gosim.bot.api.feature.chat.application.core.entity.ConversationKey;
import fr.gosim.bot.api.feature.chat.application.core.entity.Message;
import fr.gosim.bot.api.feature.chat.application.port.out.ChatDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ConversationDaoAdapter implements ChatDao {

    private final ConversationJpaRepository conversationRepository;
    private final MessageJpaRepository messageRepository;

    @Override
    public Conversation save(Conversation conversation) {
        return conversationRepository.save(conversation);
    }

    @Override
    public Conversation saveAndFlush(Conversation conversation) {
        return conversationRepository.saveAndFlush(conversation);
    }

    @Override
    public void saveMessage(Message message) {
        messageRepository.save(message);
    }

    @Override
    public Optional<Conversation> findConversation(ConversationKey key) {
        return conversationRepository.findById(key);
    }

    @Override
    public Conversation findOrCreate(ConversationKey key) {
        conversationRepository.insertIfNotExists(key.getBotId(), key.getSessionId(), LocalDateTime.now());
        return conversationRepository.findById(key).orElseThrow();
    }
}
